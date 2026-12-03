package com.soem.soem_actualizado.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entidad de la tabla Talla de la base de datos soem_oficial.
 * Reemplaza a: Modelo.Talla del proyecto de NetBeans.
 *
 * @Entity le dice a Spring que esta clase representa una tabla.
 * @Table(name = ...) es el nombre EXACTO de la tabla en MySQL/MariaDB.
 * @Column(name = ...) es el nombre EXACTO de cada columna.
 */
@Entity
@Table(name = "Talla")
public class Talla {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_talla")
    private Integer idTalla;

    @Column(name = "nombre_talla", nullable = false, length = 20)
    private String nombreTalla;

    /** Constructor vacio: JPA lo necesita para crear los objetos al leer la tabla. */
    public Talla() {
    }

    /** Constructor con todos los campos. */
    public Talla(Integer idTalla, String nombreTalla) {
        this.idTalla = idTalla;
        this.nombreTalla = nombreTalla;
    }

    public Integer getIdTalla() {
        return idTalla;
    }

    public void setIdTalla(Integer idTalla) {
        this.idTalla = idTalla;
    }

    public String getNombreTalla() {
        return nombreTalla;
    }

    public void setNombreTalla(String nombreTalla) {
        this.nombreTalla = nombreTalla;
    }
}
