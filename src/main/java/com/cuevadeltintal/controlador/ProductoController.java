package com.cuevadeltintal.controlador;

import com.cuevadeltintal.modelo.Categoria;
import com.cuevadeltintal.modelo.Producto;
import com.cuevadeltintal.servicio.ProductoService;
import com.cuevadeltintal.servicio.ValidacionException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Controlador del modulo de productos: convierte los datos de la vista y los delega al servicio.
 */
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController() {
        this.productoService = new ProductoService();
    }

    public int registrar(Categoria categoria, String nombre, String descripcion, String precioVenta,
            String cantidadDisponible, String stockMinimo, boolean estado) throws ValidacionException {
        Producto producto = construirProducto(0, categoria, nombre, descripcion, precioVenta,
                cantidadDisponible, stockMinimo, estado);
        return productoService.registrarProducto(producto);
    }

    public Optional<Producto> consultar(int idProducto) throws ValidacionException {
        return productoService.consultarProducto(idProducto);
    }

    public List<Producto> listar() throws ValidacionException {
        return productoService.listarProductos();
    }

    public List<Producto> buscarPorNombre(String nombre) throws ValidacionException {
        return productoService.buscarProductosPorNombre(nombre);
    }

    public void actualizar(int idProducto, Categoria categoria, String nombre, String descripcion,
            String precioVenta, String cantidadDisponible, String stockMinimo, boolean estado)
            throws ValidacionException {
        Producto producto = construirProducto(idProducto, categoria, nombre, descripcion, precioVenta,
                cantidadDisponible, stockMinimo, estado);
        productoService.actualizarProducto(producto);
    }

    public void eliminar(int idProducto) throws ValidacionException {
        productoService.eliminarProducto(idProducto);
    }

    private Producto construirProducto(int idProducto, Categoria categoria, String nombre, String descripcion,
            String precioVenta, String cantidadDisponible, String stockMinimo, boolean estado)
            throws ValidacionException {
        return new Producto(
                idProducto,
                categoria,
                nombre == null ? null : nombre.trim(),
                descripcion == null ? null : descripcion.trim(),
                convertirDecimal(precioVenta, "precio de venta"),
                estado,
                convertirEntero(cantidadDisponible, "cantidad disponible"),
                convertirEntero(stockMinimo, "stock minimo"));
    }

    private BigDecimal convertirDecimal(String valor, String nombreCampo) throws ValidacionException {
        try {
            return new BigDecimal(valor.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new ValidacionException("El campo " + nombreCampo + " debe ser un numero valido");
        }
    }

    private int convertirEntero(String valor, String nombreCampo) throws ValidacionException {
        try {
            return Integer.parseInt(valor.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new ValidacionException("El campo " + nombreCampo + " debe ser un numero entero");
        }
    }
}
