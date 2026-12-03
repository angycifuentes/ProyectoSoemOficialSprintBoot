package com.soem.soem_actualizado.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.sql.Timestamp;

/**
 * Entidad de la tabla Lista_Deseos de la base de datos soem_oficial.
 * Reemplaza a: (tabla usada por Controlador.TiendaDAO) del proyecto de NetBeans.
 *
 * @Entity le dice a Spring que esta clase representa una tabla.
 * @Table(name = ...) es el nombre EXACTO de la tabla en MySQL/MariaDB.
 * @Column(name = ...) es el nombre EXACTO de cada columna.
 */
@Entity
@Table(name = "Lista_Deseos")
public class ListaDeseos {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_deseo")
    private Integer idDeseo;

    @Column(name = "Usuario_id_usuario", nullable = false)
    private Integer usuarioIdUsuario;

    @Column(name = "Producto_id_producto", nullable = false)
    private Integer productoIdProducto;

    // La llena MySQL sola (DEFAULT current_timestamp), por eso no se envia en INSERT/UPDATE.
    @Column(name = "fecha_agregado", insertable = false, updatable = false)
    private Timestamp fechaAgregado;

    /** Constructor vacio: JPA lo necesita para crear los objetos al leer la tabla. */
    public ListaDeseos() {
    }

    /** Constructor con todos los campos. */
    public ListaDeseos(Integer idDeseo, Integer usuarioIdUsuario, Integer productoIdProducto, Timestamp fechaAgregado) {
        this.idDeseo = idDeseo;
        this.usuarioIdUsuario = usuarioIdUsuario;
        this.productoIdProducto = productoIdProducto;
        this.fechaAgregado = fechaAgregado;
    }

    public Integer getIdDeseo() {
        return idDeseo;
    }

    public void setIdDeseo(Integer idDeseo) {
        this.idDeseo = idDeseo;
    }

    public Integer getUsuarioIdUsuario() {
        return usuarioIdUsuario;
    }

    public void setUsuarioIdUsuario(Integer usuarioIdUsuario) {
        this.usuarioIdUsuario = usuarioIdUsuario;
    }

    public Integer getProductoIdProducto() {
        return productoIdProducto;
    }

    public void setProductoIdProducto(Integer productoIdProducto) {
        this.productoIdProducto = productoIdProducto;
    }

    public Timestamp getFechaAgregado() {
        return fechaAgregado;
    }

    public void setFechaAgregado(Timestamp fechaAgregado) {
        this.fechaAgregado = fechaAgregado;
    }
}
