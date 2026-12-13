package com.cuevadeltintal.dao;

import com.cuevadeltintal.modelo.Categoria;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Operaciones CRUD sobre la tabla categoria.
 */
public interface CategoriaDAO {

    int insertar(Categoria categoria) throws SQLException;

    Optional<Categoria> buscarPorId(int idCategoria) throws SQLException;

    List<Categoria> listarTodas() throws SQLException;

    boolean actualizar(Categoria categoria) throws SQLException;

    boolean eliminar(int idCategoria) throws SQLException;
}
