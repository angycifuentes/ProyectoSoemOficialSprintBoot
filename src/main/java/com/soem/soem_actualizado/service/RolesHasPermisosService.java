package com.soem.soem_actualizado.service;

import com.soem.soem_actualizado.entity.RolesHasPermisos;
import com.soem.soem_actualizado.repository.RolesHasPermisosRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionException;

/** Relacion rol-permiso. Reemplaza a Controlador.RolesHasPermisosDAO. */
@Service
public class RolesHasPermisosService {

    private final RolesHasPermisosRepository rolesHasPermisosRepository;

    public RolesHasPermisosService(RolesHasPermisosRepository rolesHasPermisosRepository) {
        this.rolesHasPermisosRepository = rolesHasPermisosRepository;
    }

    public boolean insertarRolesHasPermisos(RolesHasPermisos miRelacion) {
        try {
            return rolesHasPermisosRepository.insertar(miRelacion.getRolesIdRol(), miRelacion.getPermisosIdPermiso()) > 0;
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al insertar relación rol-permiso: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarRolesHasPermisos(int idRol, int idPermiso) {
        try {
            return rolesHasPermisosRepository.eliminar(idRol, idPermiso) > 0;
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al eliminar relación rol-permiso: " + e.getMessage());
            return false;
        }
    }

    public List<RolesHasPermisos> listarPorRol(int idRol) {
        try {
            return rolesHasPermisosRepository.findByRolesIdRol(idRol);
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al listar permisos del rol: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public List<RolesHasPermisos> listarRolesHasPermisos() {
        try {
            return rolesHasPermisosRepository.findAll();
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al listar relaciones rol-permiso: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
