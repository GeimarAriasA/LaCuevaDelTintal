package com.cuevadeltintal.servicio;

import com.cuevadeltintal.conexion.DAOFactory;
import com.cuevadeltintal.dao.ProductoDAO;
import com.cuevadeltintal.modelo.Producto;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.Optional;

/**
 * Reglas de negocio del modulo de productos e inventario.
 */
public class ProductoService {

    private static final int LONGITUD_MAXIMA_NOMBRE = 100;
    private static final int LONGITUD_MAXIMA_DESCRIPCION = 255;

    private final ProductoDAO productoDAO;

    public ProductoService() {
        this.productoDAO = DAOFactory.crearProductoDAO();
    }

    public int registrarProducto(Producto producto) throws ValidacionException {
        validarProducto(producto);
        try {
            return productoDAO.insertar(producto);
        } catch (SQLException e) {
            throw new ValidacionException("No se pudo registrar el producto: " + e.getMessage(), e);
        }
    }

    public Optional<Producto> consultarProducto(int idProducto) throws ValidacionException {
        try {
            return productoDAO.buscarPorId(idProducto);
        } catch (SQLException e) {
            throw new ValidacionException("No se pudo consultar el producto: " + e.getMessage(), e);
        }
    }

    public List<Producto> listarProductos() throws ValidacionException {
        try {
            return productoDAO.listarTodos();
        } catch (SQLException e) {
            throw new ValidacionException("No se pudieron consultar los productos: " + e.getMessage(), e);
        }
    }

    public List<Producto> buscarProductosPorNombre(String nombre) throws ValidacionException {
        try {
            return productoDAO.buscarPorNombre(nombre == null ? "" : nombre.trim());
        } catch (SQLException e) {
            throw new ValidacionException("No se pudo realizar la busqueda: " + e.getMessage(), e);
        }
    }

    public void actualizarProducto(Producto producto) throws ValidacionException {
        validarProducto(producto);
        try {
            if (!productoDAO.actualizar(producto)) {
                throw new ValidacionException("No existe el producto con codigo " + producto.getIdProducto());
            }
        } catch (SQLException e) {
            throw new ValidacionException("No se pudo actualizar el producto: " + e.getMessage(), e);
        }
    }

    public void eliminarProducto(int idProducto) throws ValidacionException {
        try {
            if (!productoDAO.eliminar(idProducto)) {
                throw new ValidacionException("No existe el producto con codigo " + idProducto);
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new ValidacionException(
                    "No se puede eliminar: el producto tiene compras o ventas registradas. Puede marcarlo como inactivo.", e);
        } catch (SQLException e) {
            throw new ValidacionException("No se pudo eliminar el producto: " + e.getMessage(), e);
        }
    }

    private void validarProducto(Producto producto) throws ValidacionException {
        if (producto.getNombre() == null || producto.getNombre().isBlank()) {
            throw new ValidacionException("El nombre del producto es obligatorio");
        }
        if (producto.getNombre().length() > LONGITUD_MAXIMA_NOMBRE) {
            throw new ValidacionException("El nombre no puede superar " + LONGITUD_MAXIMA_NOMBRE + " caracteres");
        }
        if (producto.getDescripcion() != null && producto.getDescripcion().length() > LONGITUD_MAXIMA_DESCRIPCION) {
            throw new ValidacionException("La descripcion no puede superar " + LONGITUD_MAXIMA_DESCRIPCION + " caracteres");
        }
        if (producto.getCategoria() == null) {
            throw new ValidacionException("Debe seleccionar una categoria");
        }
        if (producto.getPrecioVenta() == null || producto.getPrecioVenta().compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidacionException("El precio de venta debe ser un valor mayor o igual a cero");
        }
        if (producto.getCantidadDisponible() < 0 || producto.getStockMinimo() < 0) {
            throw new ValidacionException("La cantidad disponible y el stock minimo no pueden ser negativos");
        }
    }
}
