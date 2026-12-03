package com.soem.soem_actualizado.entity;

import java.io.Serializable;
import java.util.Objects;

/**
 * Llave primaria compuesta de la tabla Roles_Has_Permisos.
 * La tabla no tiene un solo id: su PRIMARY KEY es (Roles_id_rol, Permisos_id_permiso).
 * JPA exige una clase aparte (con equals y hashCode) para representar esa llave.
 */
public class RolesHasPermisosId implements Serializable {

    private static final long serialVersionUID = 1L;

    private int rolesIdRol;
    private int permisosIdPermiso;

    public RolesHasPermisosId() {
    }

    public RolesHasPermisosId(int rolesIdRol, int permisosIdPermiso) {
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RolesHasPermisosId)) return false;
        RolesHasPermisosId otro = (RolesHasPermisosId) o;
        return rolesIdRol == otro.rolesIdRol && permisosIdPermiso == otro.permisosIdPermiso;
    }

    @Override
    public int hashCode() {
        return Objects.hash(rolesIdRol, permisosIdPermiso);
    }
}
