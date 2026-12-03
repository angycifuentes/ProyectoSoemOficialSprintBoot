package com.soem.soem_actualizado.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Entidad de la tabla Configuracion_Sitio de la base de datos soem_oficial.
 * Reemplaza a: Modelo.ConfiguracionSitio del proyecto de NetBeans.
 * Solo existe una fila (id_config = 1), igual que en la base de datos.
 *
 * @Entity le dice a Spring que esta clase representa una tabla.
 * @Table(name = ...) es el nombre EXACTO de la tabla en MySQL/MariaDB.
 * @Column(name = ...) es el nombre EXACTO de cada columna.
 */
@Entity
@Table(name = "Configuracion_Sitio")
public class ConfiguracionSitio {

    @Id
    @Column(name = "id_config")
    private Integer idConfig;

    @Column(name = "nombre_tienda", nullable = false, length = 255)
    private String nombreTienda;

    @Column(name = "logo_url", length = 500)
    private String logoUrl;

    @Column(name = "favicon_url", length = 500)
    private String faviconUrl;

    @Column(name = "color_primario", nullable = false, length = 7)
    private String colorPrimario;

    @Column(name = "color_secundario", nullable = false, length = 7)
    private String colorSecundario;

    @Column(name = "color_acento", nullable = false, length = 7)
    private String colorAcento;

    @Column(name = "contacto_whatsapp", nullable = false, length = 20)
    private String contactoWhatsapp;

    @Column(name = "contacto_email", length = 150)
    private String contactoEmail;

    @Column(name = "descripcion_tienda", columnDefinition = "TEXT")
    private String descripcionTienda;

    /** Constructor vacio: JPA lo necesita para crear los objetos al leer la tabla. */
    public ConfiguracionSitio() {
    }

    /** Constructor con todos los campos. */
    public ConfiguracionSitio(Integer idConfig, String nombreTienda, String logoUrl, String faviconUrl, String colorPrimario, String colorSecundario, String colorAcento, String contactoWhatsapp, String contactoEmail, String descripcionTienda) {
        this.idConfig = idConfig;
        this.nombreTienda = nombreTienda;
        this.logoUrl = logoUrl;
        this.faviconUrl = faviconUrl;
        this.colorPrimario = colorPrimario;
        this.colorSecundario = colorSecundario;
        this.colorAcento = colorAcento;
        this.contactoWhatsapp = contactoWhatsapp;
        this.contactoEmail = contactoEmail;
        this.descripcionTienda = descripcionTienda;
    }

    public Integer getIdConfig() {
        return idConfig;
    }

    public void setIdConfig(Integer idConfig) {
        this.idConfig = idConfig;
    }

    public String getNombreTienda() {
        return nombreTienda;
    }

    public void setNombreTienda(String nombreTienda) {
        this.nombreTienda = nombreTienda;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public String getFaviconUrl() {
        return faviconUrl;
    }

    public void setFaviconUrl(String faviconUrl) {
        this.faviconUrl = faviconUrl;
    }

    public String getColorPrimario() {
        return colorPrimario;
    }

    public void setColorPrimario(String colorPrimario) {
        this.colorPrimario = colorPrimario;
    }

    public String getColorSecundario() {
        return colorSecundario;
    }

    public void setColorSecundario(String colorSecundario) {
        this.colorSecundario = colorSecundario;
    }

    public String getColorAcento() {
        return colorAcento;
    }

    public void setColorAcento(String colorAcento) {
        this.colorAcento = colorAcento;
    }

    public String getContactoWhatsapp() {
        return contactoWhatsapp;
    }

    public void setContactoWhatsapp(String contactoWhatsapp) {
        this.contactoWhatsapp = contactoWhatsapp;
    }

    public String getContactoEmail() {
        return contactoEmail;
    }

    public void setContactoEmail(String contactoEmail) {
        this.contactoEmail = contactoEmail;
    }

    public String getDescripcionTienda() {
        return descripcionTienda;
    }

    public void setDescripcionTienda(String descripcionTienda) {
        this.descripcionTienda = descripcionTienda;
    }
}
