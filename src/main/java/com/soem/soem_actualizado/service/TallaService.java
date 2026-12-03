package com.soem.soem_actualizado.service;

import com.soem.soem_actualizado.entity.Talla;
import com.soem.soem_actualizado.repository.TallaRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionException;

/** Logica de tallas. Reemplaza a Controlador.TallaDAO. */
@Service
public class TallaService {

    private final TallaRepository tallaRepository;

    public TallaService(TallaRepository tallaRepository) {
        this.tallaRepository = tallaRepository;
    }

    public boolean insertarTalla(Talla miTalla) {
        try {
            miTalla.setIdTalla(null);
            tallaRepository.save(miTalla);
            return true;
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al insertar talla: " + e.getMessage());
            return false;
        }
    }

    public Talla consultarTalla(int idTalla) {
        try {
            return tallaRepository.findById(idTalla).orElse(null);
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al consultar talla: " + e.getMessage());
            return null;
        }
    }

    public boolean actualizarTalla(Talla miTalla) {
        try {
            if (miTalla.getIdTalla() == null || !tallaRepository.existsById(miTalla.getIdTalla())) {
                return false;
            }
            tallaRepository.save(miTalla);
            return true;
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al actualizar talla: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarTalla(int idTalla) {
        try {
            if (!tallaRepository.existsById(idTalla)) {
                return false;
            }
            tallaRepository.deleteById(idTalla);
            return true;
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al eliminar talla: " + e.getMessage()
                    + "\nNota: si la talla tiene variantes de producto asociadas, primero elimínalas.");
            return false;
        }
    }

    public List<Talla> listarTallas() {
        try {
            return tallaRepository.findAllByOrderByIdTallaAsc();
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al listar tallas: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
