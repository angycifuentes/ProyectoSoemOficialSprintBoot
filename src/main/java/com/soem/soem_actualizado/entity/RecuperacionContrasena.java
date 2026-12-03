package com.soem.soem_actualizado.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.sql.Timestamp;

/**
 * Entidad de la tabla Recuperacion_Contrasena de la base de datos soem_oficial.
 * Reemplaza a: (tabla usada por Controlador.RecuperacionDAO) del proyecto de NetBeans.
 *
 * @Entity le dice a Spring que esta clase representa una tabla.
 * @Table(name = ...) es el nombre EXACTO de la tabla en MySQL/MariaDB.
 * @Column(name = ...) es el nombre EXACTO de cada columna.
 */
@Entity
@Table(name = "Recuperacion_Contrasena")
public class RecuperacionContrasena {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_recuperacion")
    private Integer idRecuperacion;

    @Column(name = "Usuario_id_Usuario", nullable = false)
    private Integer usuarioIdUsuario;

    @Column(name = "token_hash", nullable = false, length = 64)
    private String tokenHash;

    @Column(name = "fecha_expira", nullable = false)
    private Timestamp fechaExpira;

    @Column(name = "usado", nullable = false)
    private Boolean usado;

    // La llena MySQL sola (DEFAULT current_timestamp), por eso no se envia en INSERT/UPDATE.
    @Column(name = "fecha_creacion", insertable = false, updatable = false)
    private Timestamp fechaCreacion;

    /** Constructor vacio: JPA lo necesita para crear los objetos al leer la tabla. */
    public RecuperacionContrasena() {
    }

    /** Constructor con todos los campos. */
    public RecuperacionContrasena(Integer idRecuperacion, Integer usuarioIdUsuario, String tokenHash, Timestamp fechaExpira, Boolean usado, Timestamp fechaCreacion) {
        this.idRecuperacion = idRecuperacion;
        this.usuarioIdUsuario = usuarioIdUsuario;
        this.tokenHash = tokenHash;
        this.fechaExpira = fechaExpira;
        this.usado = usado;
        this.fechaCreacion = fechaCreacion;
    }

    public Integer getIdRecuperacion() {
        return idRecuperacion;
    }

    public void setIdRecuperacion(Integer idRecuperacion) {
        this.idRecuperacion = idRecuperacion;
    }

    public Integer getUsuarioIdUsuario() {
        return usuarioIdUsuario;
    }

    public void setUsuarioIdUsuario(Integer usuarioIdUsuario) {
        this.usuarioIdUsuario = usuarioIdUsuario;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public void setTokenHash(String tokenHash) {
        this.tokenHash = tokenHash;
    }

    public Timestamp getFechaExpira() {
        return fechaExpira;
    }

    public void setFechaExpira(Timestamp fechaExpira) {
        this.fechaExpira = fechaExpira;
    }

    public Boolean getUsado() {
        return usado;
    }

    public void setUsado(Boolean usado) {
        this.usado = usado;
    }

    public Timestamp getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(Timestamp fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
}
