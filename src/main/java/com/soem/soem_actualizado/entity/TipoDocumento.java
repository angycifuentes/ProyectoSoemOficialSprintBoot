package com.soem.soem_actualizado.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entidad de la tabla TipoDocumento de la base de datos soem_oficial.
 * Reemplaza a: Modelo.TipoDocumento del proyecto de NetBeans.
 * En Modelo.TipoDocumento el nombre se llamaba descripDocumento; aqui se llama
 * nombreTipo porque asi se llama la columna (nombre_tipo). Se agrega descripcion (CC, TI...).
 *
 * @Entity le dice a Spring que esta clase representa una tabla.
 * @Table(name = ...) es el nombre EXACTO de la tabla en MySQL/MariaDB.
 * @Column(name = ...) es el nombre EXACTO de cada columna.
 */
@Entity
@Table(name = "TipoDocumento")
public class TipoDocumento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idTipoDocumento")
    private Integer idTipoDocumento;

    @Column(name = "nombre_tipo", nullable = false, length = 100)
    private String nombreTipo;

    @Column(name = "descripcion", length = 255)
    private String descripcion;

    /** Constructor vacio: JPA lo necesita para crear los objetos al leer la tabla. */
    public TipoDocumento() {
    }

    /** Constructor con todos los campos. */
    public TipoDocumento(Integer idTipoDocumento, String nombreTipo, String descripcion) {
        this.idTipoDocumento = idTipoDocumento;
        this.nombreTipo = nombreTipo;
        this.descripcion = descripcion;
    }

    public Integer getIdTipoDocumento() {
        return idTipoDocumento;
    }

    public void setIdTipoDocumento(Integer idTipoDocumento) {
        this.idTipoDocumento = idTipoDocumento;
    }

    public String getNombreTipo() {
        return nombreTipo;
    }

    public void setNombreTipo(String nombreTipo) {
        this.nombreTipo = nombreTipo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}
