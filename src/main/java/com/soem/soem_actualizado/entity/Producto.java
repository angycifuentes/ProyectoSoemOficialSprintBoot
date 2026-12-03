package com.soem.soem_actualizado.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.sql.Timestamp;

/**
 * Entidad de la tabla Producto de la base de datos soem_oficial.
 * Reemplaza a: Modelo.Producto del proyecto de NetBeans.
 * Los tipos de precio se conservan IGUAL que en Modelo.Producto (float y Double)
 * para que los calculos de descuento den exactamente el mismo resultado.
 *
 * @Entity le dice a Spring que esta clase representa una tabla.
 * @Table(name = ...) es el nombre EXACTO de la tabla en MySQL/MariaDB.
 * @Column(name = ...) es el nombre EXACTO de cada columna.
 */
@Entity
@Table(name = "Producto")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    private Integer idProducto;

    @Column(name = "nombre_producto", nullable = false, length = 255)
    private String nombreProducto;

    @Column(name = "descripcion", nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "precio_producto", nullable = false)
    private float precioProducto;

    @Column(name = "precio_oferta")
    private Double precioOferta;

    @Column(name = "cantidad_stock", nullable = false)
    private int cantidadStock;

    @Column(name = "imagen_principal", length = 500)
    private String imagenPrincipal;

    @Column(name = "Categoria_id_categoria", nullable = false)
    private int categoriaIdCategoria;

    @Column(name = "SubCategoria_id_subcategoria")
    private Integer subCategoriaIdSubcategoria;

    @Column(name = "estado", nullable = false)
    private String estado;

    // La llena MySQL sola (DEFAULT current_timestamp), por eso no se envia en INSERT/UPDATE.
    @Column(name = "fecha_creacion", insertable = false, updatable = false)
    private Timestamp fechaCreacion;

    // La llena MySQL sola (DEFAULT current_timestamp), por eso no se envia en INSERT/UPDATE.
    @Column(name = "fecha_actualizacion", insertable = false, updatable = false)
    private Timestamp fechaActualizacion;

    @Column(name = "fecha_inicio_oferta")
    private Timestamp fechaInicioOferta;

    @Column(name = "fecha_fin_oferta")
    private Timestamp fechaFinOferta;

    /** Constructor vacio: JPA lo necesita para crear los objetos al leer la tabla. */
    public Producto() {
    }

    /** Constructor con todos los campos. */
    public Producto(Integer idProducto, String nombreProducto, String descripcion, float precioProducto, Double precioOferta, int cantidadStock, String imagenPrincipal, int categoriaIdCategoria, Integer subCategoriaIdSubcategoria, String estado, Timestamp fechaCreacion, Timestamp fechaActualizacion, Timestamp fechaInicioOferta, Timestamp fechaFinOferta) {
        this.idProducto = idProducto;
        this.nombreProducto = nombreProducto;
        this.descripcion = descripcion;
        this.precioProducto = precioProducto;
        this.precioOferta = precioOferta;
        this.cantidadStock = cantidadStock;
        this.imagenPrincipal = imagenPrincipal;
        this.categoriaIdCategoria = categoriaIdCategoria;
        this.subCategoriaIdSubcategoria = subCategoriaIdSubcategoria;
        this.estado = estado;
        this.fechaCreacion = fechaCreacion;
        this.fechaActualizacion = fechaActualizacion;
        this.fechaInicioOferta = fechaInicioOferta;
        this.fechaFinOferta = fechaFinOferta;
    }

    public Integer getIdProducto() {
        return idProducto;
    }

    public void setIdProducto(Integer idProducto) {
        this.idProducto = idProducto;
    }

    public String getNombreProducto() {
        return nombreProducto;
    }

    public void setNombreProducto(String nombreProducto) {
        this.nombreProducto = nombreProducto;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public float getPrecioProducto() {
        return precioProducto;
    }

    public void setPrecioProducto(float precioProducto) {
        this.precioProducto = precioProducto;
    }

    public Double getPrecioOferta() {
        return precioOferta;
    }

    public void setPrecioOferta(Double precioOferta) {
        this.precioOferta = precioOferta;
    }

    public int getCantidadStock() {
        return cantidadStock;
    }

    public void setCantidadStock(int cantidadStock) {
        this.cantidadStock = cantidadStock;
    }

    public String getImagenPrincipal() {
        return imagenPrincipal;
    }

    public void setImagenPrincipal(String imagenPrincipal) {
        this.imagenPrincipal = imagenPrincipal;
    }

    public int getCategoriaIdCategoria() {
        return categoriaIdCategoria;
    }

    public void setCategoriaIdCategoria(int categoriaIdCategoria) {
        this.categoriaIdCategoria = categoriaIdCategoria;
    }

    public Integer getSubCategoriaIdSubcategoria() {
        return subCategoriaIdSubcategoria;
    }

    public void setSubCategoriaIdSubcategoria(Integer subCategoriaIdSubcategoria) {
        this.subCategoriaIdSubcategoria = subCategoriaIdSubcategoria;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Timestamp getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(Timestamp fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public Timestamp getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(Timestamp fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }

    public Timestamp getFechaInicioOferta() {
        return fechaInicioOferta;
    }

    public void setFechaInicioOferta(Timestamp fechaInicioOferta) {
        this.fechaInicioOferta = fechaInicioOferta;
    }

    public Timestamp getFechaFinOferta() {
        return fechaFinOferta;
    }

    public void setFechaFinOferta(Timestamp fechaFinOferta) {
        this.fechaFinOferta = fechaFinOferta;
    }
}
