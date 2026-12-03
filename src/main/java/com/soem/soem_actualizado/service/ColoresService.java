package com.soem.soem_actualizado.service;

import com.soem.soem_actualizado.entity.Colores;
import com.soem.soem_actualizado.repository.ColoresRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionException;

/** Logica de colores. Reemplaza a Controlador.ColoresDAO. */
@Service
public class ColoresService {

    private final ColoresRepository coloresRepository;

    public ColoresService(ColoresRepository coloresRepository) {
        this.coloresRepository = coloresRepository;
    }

    public boolean insertarColor(Colores miColor) {
        try {
            miColor.setIdColor(null);
            coloresRepository.save(miColor);
            return true;
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al insertar color: " + e.getMessage());
            return false;
        }
    }

    public Colores consultarColor(int idColor) {
        try {
            return coloresRepository.findById(idColor).orElse(null);
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al consultar color: " + e.getMessage());
            return null;
        }
    }

    public boolean actualizarColor(Colores miColor) {
        try {
            if (miColor.getIdColor() == null || !coloresRepository.existsById(miColor.getIdColor())) {
                return false;
            }
            coloresRepository.save(miColor);
            return true;
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al actualizar color: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarColor(int idColor) {
        try {
            if (!coloresRepository.existsById(idColor)) {
                return false;
            }
            coloresRepository.deleteById(idColor);
            return true;
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al eliminar color: " + e.getMessage()
                    + "\nNota: si el color tiene variantes de producto asociadas, primero elimínalas.");
            return false;
        }
    }

    public List<Colores> listarColores() {
        try {
            return coloresRepository.findAllByOrderByIdColorAsc();
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al listar colores: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
