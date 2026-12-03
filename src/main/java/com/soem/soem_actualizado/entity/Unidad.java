package com.soem.soem_actualizado.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entidad de la tabla Unidad de la base de datos soem_oficial.
 * Reemplaza a: Modelo.Unidad del proyecto de NetBeans.
 * Nota: UnidadDAO usaba la columna Descripcion_unidad, que no existe en la tabla
 * (la columna real es nombre_unidad). Aqui se mapea a la columna real.
 *
 * @Entity le dice a Spring que esta clase representa una tabla.
 * @Table(name = ...) es el nombre EXACTO de la tabla en MySQL/MariaDB.
 * @Column(name = ...) es el nombre EXACTO de cada columna.
 */
@Entity
@Table(name = "Unidad")
public class Unidad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_unidad")
    private Integer idUnidad;

    @Column(name = "nombre_unidad", nullable = false, length = 50)
    private String nombreUnidad;

    /** Constructor vacio: JPA lo necesita para crear los objetos al leer la tabla. */
    public Unidad() {
    }

    /** Constructor con todos los campos. */
    public Unidad(Integer idUnidad, String nombreUnidad) {
        this.idUnidad = idUnidad;
        this.nombreUnidad = nombreUnidad;
    }

    public Integer getIdUnidad() {
        return idUnidad;
    }

    public void setIdUnidad(Integer idUnidad) {
        this.idUnidad = idUnidad;
    }

    public String getNombreUnidad() {
        return nombreUnidad;
    }

    public void setNombreUnidad(String nombreUnidad) {
        this.nombreUnidad = nombreUnidad;
    }
}
