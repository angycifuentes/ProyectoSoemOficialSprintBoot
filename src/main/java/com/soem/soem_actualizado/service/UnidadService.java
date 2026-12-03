package com.soem.soem_actualizado.service;

import com.soem.soem_actualizado.entity.Unidad;
import com.soem.soem_actualizado.repository.UnidadRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionException;

/** Logica de unidades. Reemplaza a Controlador.UnidadDAO (en el proyecto ninguna pagina la usa todavia). */
@Service
public class UnidadService {

    private final UnidadRepository unidadRepository;

    public UnidadService(UnidadRepository unidadRepository) {
        this.unidadRepository = unidadRepository;
    }

    /* ===================== INSERTAR UNIDAD ===================== */
    public boolean insertarUnidad(Unidad miUnidad) {
        try {
            miUnidad.setIdUnidad(null);
            unidadRepository.save(miUnidad);
            return true;
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al insertar unidad: " + e.getMessage());
            return false;
        }
    }

    /* ===================== CONSULTAR UNIDAD ===================== */
    public Unidad consultarUnidad(int idUnidad) {
        try {
            return unidadRepository.findById(idUnidad).orElse(null);
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al consultar unidad: " + e.getMessage());
            return null;
        }
    }

    /* ===================== ACTUALIZAR UNIDAD ===================== */
    public boolean actualizarUnidad(Unidad miUnidad) {
        try {
            if (miUnidad.getIdUnidad() == null || !unidadRepository.existsById(miUnidad.getIdUnidad())) {
                return false;
            }
            unidadRepository.save(miUnidad);
            return true;
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al actualizar unidad: " + e.getMessage());
            return false;
        }
    }

    /* ===================== MODIFICAR UNIDAD ===================== */
    public boolean modificarUnidad(Unidad miUnidad) {
        return actualizarUnidad(miUnidad);
    }

    /* ===================== ELIMINAR UNIDAD ===================== */
    public boolean eliminarUnidad(int idUnidad) {
        try {
            if (!unidadRepository.existsById(idUnidad)) {
                return false;
            }
            unidadRepository.deleteById(idUnidad);
            return true;
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al eliminar unidad: " + e.getMessage()
                    + "\nNota: Si la unidad tiene productos asociados, primero debes eliminarlos.");
            return false;
        }
    }

    /* ===================== LISTAR TODAS LAS UNIDADES ===================== */
    public List<Unidad> listarUnidades() {
        try {
            return unidadRepository.findAll();
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al listar unidades: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
