package com.soem.soem_actualizado.service;

import com.soem.soem_actualizado.entity.Roles;
import com.soem.soem_actualizado.repository.RolesRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionException;

/** Logica de roles. Reemplaza a Controlador.RolesDAO. */
@Service
public class RolesService {

    private final RolesRepository rolesRepository;

    public RolesService(RolesRepository rolesRepository) {
        this.rolesRepository = rolesRepository;
    }

    public boolean insertarRol(Roles miRol) {
        try {
            miRol.setIdRol(null);
            rolesRepository.save(miRol);
            return true;
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al insertar rol: " + e.getMessage());
            return false;
        }
    }

    public Roles consultarRol(int idRol) {
        try {
            return rolesRepository.findById(idRol).orElse(null);
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al consultar rol: " + e.getMessage());
            return null;
        }
    }

    public boolean actualizarRol(Roles miRol) {
        try {
            if (miRol.getIdRol() == null || !rolesRepository.existsById(miRol.getIdRol())) {
                return false;
            }
            rolesRepository.save(miRol);
            return true;
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al actualizar rol: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarRol(int idRol) {
        try {
            if (!rolesRepository.existsById(idRol)) {
                return false;
            }
            rolesRepository.deleteById(idRol);
            return true;
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al eliminar rol: " + e.getMessage()
                    + "\nNota: si el rol tiene usuarios asociados, primero reasígnalos.");
            return false;
        }
    }

    public List<Roles> listarRoles() {
        try {
            return rolesRepository.findAllByOrderByIdRolAsc();
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al listar roles: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
