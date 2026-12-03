package com.soem.soem_actualizado.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.sql.Date;
import java.sql.Timestamp;

/**
 * Entidad de la tabla Usuario de la base de datos soem_oficial.
 * Reemplaza a: Modelo.Usuario del proyecto de NetBeans.
 * Nota: Modelo.Usuario tenia un campo productoIdProducto que NO existe en la tabla
 * Usuario (ningun DAO lo usaba), por eso no se incluye aqui.
 *
 * @Entity le dice a Spring que esta clase representa una tabla.
 * @Table(name = ...) es el nombre EXACTO de la tabla en MySQL/MariaDB.
 * @Column(name = ...) es el nombre EXACTO de cada columna.
 */
@Entity
@Table(name = "Usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_Usuario")
    private Integer idUsuario;

    @Column(name = "Nombre_Usuario", nullable = false, length = 100)
    private String nombreUsuario;

    @Column(name = "Apellido_Usuario", nullable = false, length = 100)
    private String apellidoUsuario;

    @Column(name = "Numero_Documento", nullable = false, length = 20)
    private String numeroDocumento;

    @Column(name = "Telefono", length = 20)
    private String telefono;

    @Column(name = "correo", nullable = false, length = 150)
    private String correo;

    @Column(name = "Contrasena", nullable = false, length = 255)
    private String contrasena;

    @Column(name = "Direccion", length = 255)
    private String direccion;

    @Column(name = "Fecha_nacimiento")
    private Date fechaNacimiento;

    @Column(name = "Fecha_vencimiento")
    private Date fechaVencimiento;

    @Column(name = "Autorizacion_datos", nullable = false)
    private String autorizacionDatos;

    @Column(name = "Roles_id_rol", nullable = false)
    private int rolesIdRol;

    @Column(name = "TipoDocumento_idTipoDocumento", nullable = false)
    private int tipoDocumentoIdTipoDocumento;

    // La llena MySQL sola (DEFAULT current_timestamp), por eso no se envia en INSERT/UPDATE.
    @Column(name = "fecha_registro", insertable = false, updatable = false)
    private Timestamp fechaRegistro;

    // La llena MySQL sola (DEFAULT current_timestamp), por eso no se envia en INSERT/UPDATE.
    @Column(name = "fecha_actualizacion", insertable = false, updatable = false)
    private Timestamp fechaActualizacion;

    /** Constructor vacio: JPA lo necesita para crear los objetos al leer la tabla. */
    public Usuario() {
    }

    /** Constructor con todos los campos. */
    public Usuario(Integer idUsuario, String nombreUsuario, String apellidoUsuario, String numeroDocumento, String telefono, String correo, String contrasena, String direccion, Date fechaNacimiento, Date fechaVencimiento, String autorizacionDatos, int rolesIdRol, int tipoDocumentoIdTipoDocumento, Timestamp fechaRegistro, Timestamp fechaActualizacion) {
        this.idUsuario = idUsuario;
        this.nombreUsuario = nombreUsuario;
        this.apellidoUsuario = apellidoUsuario;
        this.numeroDocumento = numeroDocumento;
        this.telefono = telefono;
        this.correo = correo;
        this.contrasena = contrasena;
        this.direccion = direccion;
        this.fechaNacimiento = fechaNacimiento;
        this.fechaVencimiento = fechaVencimiento;
        this.autorizacionDatos = autorizacionDatos;
        this.rolesIdRol = rolesIdRol;
        this.tipoDocumentoIdTipoDocumento = tipoDocumentoIdTipoDocumento;
        this.fechaRegistro = fechaRegistro;
        this.fechaActualizacion = fechaActualizacion;
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public String getApellidoUsuario() {
        return apellidoUsuario;
    }

    public void setApellidoUsuario(String apellidoUsuario) {
        this.apellidoUsuario = apellidoUsuario;
    }

    public String getNumeroDocumento() {
        return numeroDocumento;
    }

    public void setNumeroDocumento(String numeroDocumento) {
        this.numeroDocumento = numeroDocumento;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public Date getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(Date fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public Date getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(Date fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    public String getAutorizacionDatos() {
        return autorizacionDatos;
    }

    public void setAutorizacionDatos(String autorizacionDatos) {
        this.autorizacionDatos = autorizacionDatos;
    }

    public int getRolesIdRol() {
        return rolesIdRol;
    }

    public void setRolesIdRol(int rolesIdRol) {
        this.rolesIdRol = rolesIdRol;
    }

    public int getTipoDocumentoIdTipoDocumento() {
        return tipoDocumentoIdTipoDocumento;
    }

    public void setTipoDocumentoIdTipoDocumento(int tipoDocumentoIdTipoDocumento) {
        this.tipoDocumentoIdTipoDocumento = tipoDocumentoIdTipoDocumento;
    }

    public Timestamp getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(Timestamp fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public Timestamp getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(Timestamp fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }
}
