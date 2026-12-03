package com.soem.soem_actualizado.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entidad de la tabla Colores de la base de datos soem_oficial.
 * Reemplaza a: Modelo.Colores del proyecto de NetBeans.
 *
 * @Entity le dice a Spring que esta clase representa una tabla.
 * @Table(name = ...) es el nombre EXACTO de la tabla en MySQL/MariaDB.
 * @Column(name = ...) es el nombre EXACTO de cada columna.
 */
@Entity
@Table(name = "Colores")
public class Colores {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_color")
    private Integer idColor;

    @Column(name = "nombre_color", nullable = false, length = 50)
    private String nombreColor;

    @Column(name = "codigo_hexadecimal", nullable = false, length = 7)
    private String codigoHexadecimal;

    /** Constructor vacio: JPA lo necesita para crear los objetos al leer la tabla. */
    public Colores() {
    }

    /** Constructor con todos los campos. */
    public Colores(Integer idColor, String nombreColor, String codigoHexadecimal) {
        this.idColor = idColor;
        this.nombreColor = nombreColor;
        this.codigoHexadecimal = codigoHexadecimal;
    }

    public Integer getIdColor() {
        return idColor;
    }

    public void setIdColor(Integer idColor) {
        this.idColor = idColor;
    }

    public String getNombreColor() {
        return nombreColor;
    }

    public void setNombreColor(String nombreColor) {
        this.nombreColor = nombreColor;
    }

    public String getCodigoHexadecimal() {
        return codigoHexadecimal;
    }

    public void setCodigoHexadecimal(String codigoHexadecimal) {
        this.codigoHexadecimal = codigoHexadecimal;
    }
}
