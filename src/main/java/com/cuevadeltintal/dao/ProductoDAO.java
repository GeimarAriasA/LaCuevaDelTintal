package com.cuevadeltintal.dao;

import com.cuevadeltintal.modelo.Producto;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Operaciones CRUD sobre las tablas producto e inventario.
 */
public interface ProductoDAO {

    int insertar(Producto producto) throws SQLException;

    Optional<Producto> buscarPorId(int idProducto) throws SQLException;

    List<Producto> listarTodos() throws SQLException;

    List<Producto> buscarPorNombre(String nombre) throws SQLException;

    boolean actualizar(Producto producto) throws SQLException;

    boolean eliminar(int idProducto) throws SQLException;
}
