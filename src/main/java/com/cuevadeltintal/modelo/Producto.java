package com.cuevadeltintal.modelo;

import java.math.BigDecimal;

/**
 * Representa un producto comercializado en el bar junto con su informacion de inventario.
 */
public class Producto {

    private int idProducto;
    private Categoria categoria;
    private String nombre;
    private String descripcion;
    private BigDecimal precioVenta;
    private boolean estado;
    private int cantidadDisponible;
    private int stockMinimo;

    public Producto() {
        this.estado = true;
    }

    public Producto(int idProducto, Categoria categoria, String nombre, String descripcion,
            BigDecimal precioVenta, boolean estado, int cantidadDisponible, int stockMinimo) {
        this.idProducto = idProducto;
        this.categoria = categoria;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precioVenta = precioVenta;
        this.estado = estado;
        this.cantidadDisponible = cantidadDisponible;
        this.stockMinimo = stockMinimo;
    }

    public boolean tieneStockBajo() {
        return cantidadDisponible <= stockMinimo;
    }

    public int getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(int idProducto) {
        this.idProducto = idProducto;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getPrecioVenta() {
        return precioVenta;
    }

    public void setPrecioVenta(BigDecimal precioVenta) {
        this.precioVenta = precioVenta;
    }

    public boolean isEstado() {
        return estado;
    }

    public void setEstado(boolean estado) {
        this.estado = estado;
    }

    public int getCantidadDisponible() {
        return cantidadDisponible;
    }

    public void setCantidadDisponible(int cantidadDisponible) {
        this.cantidadDisponible = cantidadDisponible;
    }

    public int getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(int stockMinimo) {
        this.stockMinimo = stockMinimo;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
