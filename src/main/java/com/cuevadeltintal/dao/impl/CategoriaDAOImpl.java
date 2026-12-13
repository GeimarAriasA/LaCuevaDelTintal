package com.cuevadeltintal.dao.impl;

import com.cuevadeltintal.conexion.ConexionDB;
import com.cuevadeltintal.dao.CategoriaDAO;
import com.cuevadeltintal.modelo.Categoria;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementacion JDBC de CategoriaDAO.
 */
public class CategoriaDAOImpl implements CategoriaDAO {

    private static final String SQL_INSERTAR =
            "INSERT INTO categoria (nombre, descripcion) VALUES (?, ?)";
    private static final String SQL_BUSCAR_POR_ID =
            "SELECT id_categoria, nombre, descripcion FROM categoria WHERE id_categoria = ?";
    private static final String SQL_LISTAR_TODAS =
            "SELECT id_categoria, nombre, descripcion FROM categoria ORDER BY nombre";
    private static final String SQL_ACTUALIZAR =
            "UPDATE categoria SET nombre = ?, descripcion = ? WHERE id_categoria = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM categoria WHERE id_categoria = ?";

    @Override
    public int insertar(Categoria categoria) throws SQLException {
        try (Connection conexion = ConexionDB.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, categoria.getNombre());
            sentencia.setString(2, categoria.getDescripcion());
            sentencia.executeUpdate();
            try (ResultSet llaves = sentencia.getGeneratedKeys()) {
                if (llaves.next()) {
                    categoria.setIdCategoria(llaves.getInt(1));
                }
            }
            return categoria.getIdCategoria();
        }
    }

    @Override
    public Optional<Categoria> buscarPorId(int idCategoria) throws SQLException {
        try (Connection conexion = ConexionDB.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_POR_ID)) {
            sentencia.setInt(1, idCategoria);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? Optional.of(mapearCategoria(resultado)) : Optional.empty();
            }
        }
    }

    @Override
    public List<Categoria> listarTodas() throws SQLException {
        List<Categoria> categorias = new ArrayList<>();
        try (Connection conexion = ConexionDB.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR_TODAS);
                ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                categorias.add(mapearCategoria(resultado));
            }
        }
        return categorias;
    }

    @Override
    public boolean actualizar(Categoria categoria) throws SQLException {
        try (Connection conexion = ConexionDB.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR)) {
            sentencia.setString(1, categoria.getNombre());
            sentencia.setString(2, categoria.getDescripcion());
            sentencia.setInt(3, categoria.getIdCategoria());
            return sentencia.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(int idCategoria) throws SQLException {
        try (Connection conexion = ConexionDB.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {
            sentencia.setInt(1, idCategoria);
            return sentencia.executeUpdate() > 0;
        }
    }

    private Categoria mapearCategoria(ResultSet resultado) throws SQLException {
        return new Categoria(
                resultado.getInt("id_categoria"),
                resultado.getString("nombre"),
                resultado.getString("descripcion"));
    }
}
