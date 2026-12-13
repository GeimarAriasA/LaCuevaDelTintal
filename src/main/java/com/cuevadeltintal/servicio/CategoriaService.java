package com.cuevadeltintal.servicio;

import com.cuevadeltintal.conexion.DAOFactory;
import com.cuevadeltintal.dao.CategoriaDAO;
import com.cuevadeltintal.modelo.Categoria;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

/**
 * Reglas de negocio del modulo de categorias.
 */
public class CategoriaService {

    private static final int LONGITUD_MAXIMA_NOMBRE = 100;

    private final CategoriaDAO categoriaDAO;

    public CategoriaService() {
        this.categoriaDAO = DAOFactory.crearCategoriaDAO();
    }

    public int registrarCategoria(Categoria categoria) throws ValidacionException {
        validarCategoria(categoria);
        try {
            return categoriaDAO.insertar(categoria);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new ValidacionException("Ya existe una categoria con el nombre " + categoria.getNombre(), e);
        } catch (SQLException e) {
            throw new ValidacionException("No se pudo registrar la categoria: " + e.getMessage(), e);
        }
    }

    public List<Categoria> listarCategorias() throws ValidacionException {
        try {
            return categoriaDAO.listarTodas();
        } catch (SQLException e) {
            throw new ValidacionException("No se pudieron consultar las categorias: " + e.getMessage(), e);
        }
    }

    public void actualizarCategoria(Categoria categoria) throws ValidacionException {
        validarCategoria(categoria);
        try {
            if (!categoriaDAO.actualizar(categoria)) {
                throw new ValidacionException("No existe la categoria con codigo " + categoria.getIdCategoria());
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new ValidacionException("Ya existe una categoria con el nombre " + categoria.getNombre(), e);
        } catch (SQLException e) {
            throw new ValidacionException("No se pudo actualizar la categoria: " + e.getMessage(), e);
        }
    }

    public void eliminarCategoria(int idCategoria) throws ValidacionException {
        try {
            if (!categoriaDAO.eliminar(idCategoria)) {
                throw new ValidacionException("No existe la categoria con codigo " + idCategoria);
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new ValidacionException("No se puede eliminar: la categoria tiene productos asociados", e);
        } catch (SQLException e) {
            throw new ValidacionException("No se pudo eliminar la categoria: " + e.getMessage(), e);
        }
    }

    private void validarCategoria(Categoria categoria) throws ValidacionException {
        if (categoria.getNombre() == null || categoria.getNombre().isBlank()) {
            throw new ValidacionException("El nombre de la categoria es obligatorio");
        }
        if (categoria.getNombre().length() > LONGITUD_MAXIMA_NOMBRE) {
            throw new ValidacionException("El nombre no puede superar " + LONGITUD_MAXIMA_NOMBRE + " caracteres");
        }
    }
}
