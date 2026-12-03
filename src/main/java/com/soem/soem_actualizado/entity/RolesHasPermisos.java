package com.soem.soem_actualizado.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

/**
 * Entidad de la tabla Roles_Has_Permisos de la base de datos soem_oficial.
 * Reemplaza a: Modelo.RolesHasPermisos del proyecto de NetBeans.
 *
 * @Entity le dice a Spring que esta clase representa una tabla.
 * @Table(name = ...) es el nombre EXACTO de la tabla en MySQL/MariaDB.
 * @Column(name = ...) es el nombre EXACTO de cada columna.
 */
@Entity
@Table(name = "Roles_Has_Permisos")
@IdClass(RolesHasPermisosId.class)
public class RolesHasPermisos {

    @Id
    @Column(name = "Roles_id_rol")
    private int rolesIdRol;

    @Id
    @Column(name = "Permisos_id_permiso")
    private int permisosIdPermiso;

    /** Constructor vacio: JPA lo necesita para crear los objetos al leer la tabla. */
    public RolesHasPermisos() {
    }

    /** Constructor con todos los campos. */
    public RolesHasPermisos(int rolesIdRol, int permisosIdPermiso) {
        this.rolesIdRol = rolesIdRol;
        this.permisosIdPermiso = permisosIdPermiso;
    }

    public int getRolesIdRol() {
        return rolesIdRol;
    }

    public void setRolesIdRol(int rolesIdRol) {
        this.rolesIdRol = rolesIdRol;
    }

    public int getPermisosIdPermiso() {
        return permisosIdPermiso;
    }

    public void setPermisosIdPermiso(int permisosIdPermiso) {
        this.permisosIdPermiso = permisosIdPermiso;
    }
}
