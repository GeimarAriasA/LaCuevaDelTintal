package com.cuevadeltintal.dao.impl;

import com.cuevadeltintal.conexion.ConexionDB;
import com.cuevadeltintal.dao.ProductoDAO;
import com.cuevadeltintal.modelo.Categoria;
import com.cuevadeltintal.modelo.Producto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementacion JDBC de ProductoDAO. Cada producto tiene un registro 1:1 en inventario,
 * por eso las operaciones de insercion y actualizacion se ejecutan dentro de una transaccion.
 */
public class ProductoDAOImpl implements ProductoDAO {

    private static final String SQL_SELECT_BASE =
            "SELECT p.id_producto, p.nombre, p.descripcion, p.precio_venta, p.estado, "
            + "c.id_categoria, c.nombre AS nombre_categoria, c.descripcion AS descripcion_categoria, "
            + "i.cantidad_disponible, i.stock_minimo "
            + "FROM producto p "
            + "INNER JOIN categoria c ON c.id_categoria = p.id_categoria "
            + "LEFT JOIN inventario i ON i.id_producto = p.id_producto ";
    private static final String SQL_INSERTAR_PRODUCTO =
            "INSERT INTO producto (id_categoria, nombre, descripcion, precio_venta, estado) VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_INSERTAR_INVENTARIO =
            "INSERT INTO inventario (id_producto, cantidad_disponible, stock_minimo) VALUES (?, ?, ?)";
    private static final String SQL_BUSCAR_POR_ID =
            SQL_SELECT_BASE + "WHERE p.id_producto = ?";
    private static final String SQL_LISTAR_TODOS =
            SQL_SELECT_BASE + "ORDER BY p.id_producto";
    private static final String SQL_BUSCAR_POR_NOMBRE =
            SQL_SELECT_BASE + "WHERE p.nombre LIKE ? ORDER BY p.nombre";
    private static final String SQL_ACTUALIZAR_PRODUCTO =
            "UPDATE producto SET id_categoria = ?, nombre = ?, descripcion = ?, precio_venta = ?, estado = ? "
            + "WHERE id_producto = ?";
    private static final String SQL_ACTUALIZAR_INVENTARIO =
            "INSERT INTO inventario (id_producto, cantidad_disponible, stock_minimo) VALUES (?, ?, ?) "
            + "ON DUPLICATE KEY UPDATE cantidad_disponible = VALUES(cantidad_disponible), "
            + "stock_minimo = VALUES(stock_minimo)";
    private static final String SQL_ELIMINAR =
            "DELETE FROM producto WHERE id_producto = ?";

    @Override
    public int insertar(Producto producto) throws SQLException {
        try (Connection conexion = ConexionDB.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement sentenciaProducto = conexion.prepareStatement(SQL_INSERTAR_PRODUCTO, Statement.RETURN_GENERATED_KEYS);
                    PreparedStatement sentenciaInventario = conexion.prepareStatement(SQL_INSERTAR_INVENTARIO)) {
                sentenciaProducto.setInt(1, producto.getCategoria().getIdCategoria());
                sentenciaProducto.setString(2, producto.getNombre());
                sentenciaProducto.setString(3, producto.getDescripcion());
                sentenciaProducto.setBigDecimal(4, producto.getPrecioVenta());
                sentenciaProducto.setBoolean(5, producto.isEstado());
                sentenciaProducto.executeUpdate();
                try (ResultSet llaves = sentenciaProducto.getGeneratedKeys()) {
                    if (llaves.next()) {
                        producto.setIdProducto(llaves.getInt(1));
                    }
                }

                sentenciaInventario.setInt(1, producto.getIdProducto());
                sentenciaInventario.setInt(2, producto.getCantidadDisponible());
                sentenciaInventario.setInt(3, producto.getStockMinimo());
                sentenciaInventario.executeUpdate();

                conexion.commit();
                return producto.getIdProducto();
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        }
    }

    @Override
    public Optional<Producto> buscarPorId(int idProducto) throws SQLException {
        try (Connection conexion = ConexionDB.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_POR_ID)) {
            sentencia.setInt(1, idProducto);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? Optional.of(mapearProducto(resultado)) : Optional.empty();
            }
        }
    }

    @Override
    public List<Producto> listarTodos() throws SQLException {
        try (Connection conexion = ConexionDB.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR_TODOS)) {
            return ejecutarConsulta(sentencia);
        }
    }

    @Override
    public List<Producto> buscarPorNombre(String nombre) throws SQLException {
        try (Connection conexion = ConexionDB.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_POR_NOMBRE)) {
            sentencia.setString(1, "%" + nombre + "%");
            return ejecutarConsulta(sentencia);
        }
    }

    @Override
    public boolean actualizar(Producto producto) throws SQLException {
        try (Connection conexion = ConexionDB.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try (PreparedStatement sentenciaProducto = conexion.prepareStatement(SQL_ACTUALIZAR_PRODUCTO);
                    PreparedStatement sentenciaInventario = conexion.prepareStatement(SQL_ACTUALIZAR_INVENTARIO)) {
                sentenciaProducto.setInt(1, producto.getCategoria().getIdCategoria());
                sentenciaProducto.setString(2, producto.getNombre());
                sentenciaProducto.setString(3, producto.getDescripcion());
                sentenciaProducto.setBigDecimal(4, producto.getPrecioVenta());
                sentenciaProducto.setBoolean(5, producto.isEstado());
                sentenciaProducto.setInt(6, producto.getIdProducto());
                boolean actualizado = sentenciaProducto.executeUpdate() > 0;

                if (actualizado) {
                    sentenciaInventario.setInt(1, producto.getIdProducto());
                    sentenciaInventario.setInt(2, producto.getCantidadDisponible());
                    sentenciaInventario.setInt(3, producto.getStockMinimo());
                    sentenciaInventario.executeUpdate();
                }

                conexion.commit();
                return actualizado;
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        }
    }

    @Override
    public boolean eliminar(int idProducto) throws SQLException {
        try (Connection conexion = ConexionDB.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {
            sentencia.setInt(1, idProducto);
            return sentencia.executeUpdate() > 0;
        }
    }

    private List<Producto> ejecutarConsulta(PreparedStatement sentencia) throws SQLException {
        List<Producto> productos = new ArrayList<>();
        try (ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                productos.add(mapearProducto(resultado));
            }
        }
        return productos;
    }

    private Producto mapearProducto(ResultSet resultado) throws SQLException {
        Categoria categoria = new Categoria(
                resultado.getInt("id_categoria"),
                resultado.getString("nombre_categoria"),
                resultado.getString("descripcion_categoria"));
        return new Producto(
                resultado.getInt("id_producto"),
                categoria,
                resultado.getString("nombre"),
                resultado.getString("descripcion"),
                resultado.getBigDecimal("precio_venta"),
                resultado.getBoolean("estado"),
                resultado.getInt("cantidad_disponible"),
                resultado.getInt("stock_minimo"));
    }
}
