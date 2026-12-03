package com.soem.soem_actualizado.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

/**
 * Entidad de la tabla Productos_Has_Colores de la base de datos soem_oficial.
 * Reemplaza a: Modelo.ProductosHasColores del proyecto de NetBeans.
 *
 * @Entity le dice a Spring que esta clase representa una tabla.
 * @Table(name = ...) es el nombre EXACTO de la tabla en MySQL/MariaDB.
 * @Column(name = ...) es el nombre EXACTO de cada columna.
 */
@Entity
@Table(name = "Productos_Has_Colores")
@IdClass(ProductosHasColoresId.class)
public class ProductosHasColores {

    @Id
    @Column(name = "Producto_id_producto")
    private int productoIdProducto;

    @Id
    @Column(name = "Colores_id_color")
    private int coloresIdColor;

    @Id
    @Column(name = "Talla_id_talla")
    private int tallaIdTalla;

    @Column(name = "cantidad_disponible", nullable = false)
    private int cantidadDisponible;

    /** Constructor vacio: JPA lo necesita para crear los objetos al leer la tabla. */
    public ProductosHasColores() {
    }

    /** Constructor con todos los campos. */
    public ProductosHasColores(int productoIdProducto, int coloresIdColor, int tallaIdTalla, int cantidadDisponible) {
        this.productoIdProducto = productoIdProducto;
        this.coloresIdColor = coloresIdColor;
        this.tallaIdTalla = tallaIdTalla;
        this.cantidadDisponible = cantidadDisponible;
    }

    public int getProductoIdProducto() {
        return productoIdProducto;
    }

    public void setProductoIdProducto(int productoIdProducto) {
        this.productoIdProducto = productoIdProducto;
    }

    public int getColoresIdColor() {
        return coloresIdColor;
    }

    public void setColoresIdColor(int coloresIdColor) {
        this.coloresIdColor = coloresIdColor;
    }

    public int getTallaIdTalla() {
        return tallaIdTalla;
    }

    public void setTallaIdTalla(int tallaIdTalla) {
        this.tallaIdTalla = tallaIdTalla;
    }

    public int getCantidadDisponible() {
        return cantidadDisponible;
    }

    public void setCantidadDisponible(int cantidadDisponible) {
        this.cantidadDisponible = cantidadDisponible;
    }
}
