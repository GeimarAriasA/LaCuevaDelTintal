package com.cuevadeltintal.conexion;

import com.cuevadeltintal.dao.CategoriaDAO;
import com.cuevadeltintal.dao.ProductoDAO;
import com.cuevadeltintal.dao.impl.CategoriaDAOImpl;
import com.cuevadeltintal.dao.impl.ProductoDAOImpl;

/**
 * Patron Factory: centraliza la creacion de los objetos DAO del sistema.
 */
public final class DAOFactory {

    private DAOFactory() {
    }

    public static CategoriaDAO crearCategoriaDAO() {
        return new CategoriaDAOImpl();
    }

    public static ProductoDAO crearProductoDAO() {
        return new ProductoDAOImpl();
    }
}
