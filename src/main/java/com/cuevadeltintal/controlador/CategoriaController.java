package com.cuevadeltintal.controlador;

import com.cuevadeltintal.modelo.Categoria;
import com.cuevadeltintal.servicio.CategoriaService;
import com.cuevadeltintal.servicio.ValidacionException;
import java.util.List;

/**
 * Controlador del modulo de categorias: recibe las acciones de la vista y las delega al servicio.
 */
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController() {
        this.categoriaService = new CategoriaService();
    }

    public int registrar(String nombre, String descripcion) throws ValidacionException {
        return categoriaService.registrarCategoria(new Categoria(0, limpiar(nombre), limpiar(descripcion)));
    }

    public List<Categoria> listar() throws ValidacionException {
        return categoriaService.listarCategorias();
    }

    public void actualizar(int idCategoria, String nombre, String descripcion) throws ValidacionException {
        categoriaService.actualizarCategoria(new Categoria(idCategoria, limpiar(nombre), limpiar(descripcion)));
    }

    public void eliminar(int idCategoria) throws ValidacionException {
        categoriaService.eliminarCategoria(idCategoria);
    }

    private String limpiar(String texto) {
        return texto == null ? null : texto.trim();
    }
}
