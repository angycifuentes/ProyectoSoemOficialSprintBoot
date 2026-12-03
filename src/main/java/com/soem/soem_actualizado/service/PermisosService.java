package com.soem.soem_actualizado.service;

import com.soem.soem_actualizado.entity.Permisos;
import com.soem.soem_actualizado.repository.PermisosRepository;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionException;

/** Logica de permisos. Reemplaza a Controlador.PermisosDAO. */
@Service
public class PermisosService {

    private final PermisosRepository permisosRepository;

    public PermisosService(PermisosRepository permisosRepository) {
        this.permisosRepository = permisosRepository;
    }

    public boolean insertarPermiso(Permisos miPermiso) {
        try {
            miPermiso.setIdPermiso(null);
            permisosRepository.save(miPermiso);
            return true;
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al insertar permiso: " + e.getMessage());
            return false;
        }
    }

    public Permisos consultarPermiso(int idPermiso) {
        try {
            return permisosRepository.findById(idPermiso).orElse(null);
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al consultar permiso: " + e.getMessage());
            return null;
        }
    }

    public boolean actualizarPermiso(Permisos miPermiso) {
        try {
            if (miPermiso.getIdPermiso() == null || !permisosRepository.existsById(miPermiso.getIdPermiso())) {
                return false;
            }
            permisosRepository.save(miPermiso);
            return true;
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al actualizar permiso: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarPermiso(int idPermiso) {
        try {
            if (!permisosRepository.existsById(idPermiso)) {
                return false;
            }
            permisosRepository.deleteById(idPermiso);
            return true;
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al eliminar permiso: " + e.getMessage()
                    + "\nNota: si el permiso está asociado a roles, primero elimina la relación.");
            return false;
        }
    }

    public List<Permisos> listarPermisos() {
        try {
            return permisosRepository.findAllByOrderByIdPermisoAsc();
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al listar permisos: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /** true si el rol dado tiene el permiso indicado (por nombre_permiso), vía Roles_Has_Permisos. */
    public boolean rolTienePermiso(int rolId, String nombrePermiso) {
        try {
            Number filas = permisosRepository.contarPermisoDeRol(rolId, nombrePermiso);
            return filas != null && filas.longValue() > 0;
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al verificar permiso: " + e.getMessage());
            return false;
        }
    }

    /** Todos los nombre_permiso de un rol en una sola consulta (para no repetir rolTienePermiso por cada chequeo). */
    public Set<String> permisosDeRol(int rolId) {
        try {
            return new HashSet<>(permisosRepository.nombresPermisosDeRol(rolId));
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al listar permisos del rol: " + e.getMessage());
            return new HashSet<>();
        }
    }
}
