package com.cuevadeltintal.principal;

import com.cuevadeltintal.controlador.CategoriaController;
import com.cuevadeltintal.controlador.ProductoController;
import com.cuevadeltintal.modelo.Categoria;
import com.cuevadeltintal.modelo.Producto;
import com.cuevadeltintal.servicio.ValidacionException;

/**
 * Prueba por consola de las operaciones CRUD (insertar, consultar, actualizar y eliminar)
 * del modulo de productos usando JDBC.
 */
public class PruebaCrudConsola {

    public static void main(String[] args) throws ValidacionException {
        CategoriaController categoriaController = new CategoriaController();
        ProductoController productoController = new ProductoController();

        System.out.println("1. INSERTAR categoria y producto");
        int idCategoria = categoriaController.registrar("Cocteles prueba", "Categoria creada por la prueba CRUD");
        Categoria categoria = new Categoria(idCategoria, "Cocteles prueba", null);
        int idProducto = productoController.registrar(categoria, "Mojito", "Ron, menta y limon",
                "18000", "20", "5", true);
        System.out.println("   Categoria creada con codigo " + idCategoria + ", producto creado con codigo " + idProducto);

        System.out.println("2. CONSULTAR productos");
        for (Producto producto : productoController.listar()) {
            System.out.println("   " + describir(producto));
        }
        System.out.println("   Busqueda por nombre 'moj': " + productoController.buscarPorNombre("moj"));

        System.out.println("3. ACTUALIZAR producto " + idProducto);
        productoController.actualizar(idProducto, categoria, "Mojito de maracuya", "Ron, menta y maracuya",
                "20000", "3", "5", true);
        Producto productoActualizado = productoController.consultar(idProducto).orElseThrow();
        System.out.println("   " + describir(productoActualizado) + " | stock bajo: " + productoActualizado.tieneStockBajo());

        System.out.println("4. ELIMINAR producto y categoria de prueba");
        productoController.eliminar(idProducto);
        categoriaController.eliminar(idCategoria);
        System.out.println("   Producto existe despues de eliminar: " + productoController.consultar(idProducto).isPresent());

        System.out.println("Prueba CRUD finalizada correctamente");
    }

    private static String describir(Producto producto) {
        return producto.getIdProducto() + " - " + producto.getNombre() + " (" + producto.getCategoria().getNombre()
                + ") $" + producto.getPrecioVenta() + " | cantidad: " + producto.getCantidadDisponible()
                + " | stock minimo: " + producto.getStockMinimo();
    }
}
