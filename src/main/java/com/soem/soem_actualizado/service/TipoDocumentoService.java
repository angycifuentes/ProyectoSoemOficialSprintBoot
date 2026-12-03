package com.soem.soem_actualizado.service;

import com.soem.soem_actualizado.entity.TipoDocumento;
import com.soem.soem_actualizado.repository.TipoDocumentoRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionException;

/** Logica de tipos de documento. Reemplaza a Controlador.TipoDocumentoDAO. */
@Service
public class TipoDocumentoService {

    private final TipoDocumentoRepository tipoDocumentoRepository;

    public TipoDocumentoService(TipoDocumentoRepository tipoDocumentoRepository) {
        this.tipoDocumentoRepository = tipoDocumentoRepository;
    }

    /* ===================== INSERTAR TIPO DE DOCUMENTO ===================== */
    public boolean insertarTipoDocumento(TipoDocumento miTipoDocumento) {
        try {
            miTipoDocumento.setIdTipoDocumento(null);
            tipoDocumentoRepository.save(miTipoDocumento);
            return true;
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al insertar tipo de documento: " + e.getMessage());
            return false;
        }
    }

    /* ===================== CONSULTAR TIPO DE DOCUMENTO ===================== */
    public TipoDocumento consultarTipoDocumento(int idTipoDocumento) {
        try {
            return tipoDocumentoRepository.findById(idTipoDocumento).orElse(null);
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al consultar tipo de documento: " + e.getMessage());
            return null;
        }
    }

    /* ===================== ACTUALIZAR TIPO DE DOCUMENTO ===================== */
    public boolean actualizarTipoDocumento(TipoDocumento miTipoDocumento) {
        try {
            if (miTipoDocumento.getIdTipoDocumento() == null
                    || !tipoDocumentoRepository.existsById(miTipoDocumento.getIdTipoDocumento())) {
                return false;
            }
            tipoDocumentoRepository.save(miTipoDocumento);
            return true;
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al actualizar tipo de documento: " + e.getMessage());
            return false;
        }
    }

    /* ===================== MODIFICAR TIPO DE DOCUMENTO ===================== */
    public boolean modificarTipoDocumento(TipoDocumento miTipoDocumento) {
        return actualizarTipoDocumento(miTipoDocumento);
    }

    /* ===================== ELIMINAR TIPO DE DOCUMENTO ===================== */
    public boolean eliminarTipoDocumento(int idTipoDocumento) {
        try {
            if (!tipoDocumentoRepository.existsById(idTipoDocumento)) {
                return false;
            }
            tipoDocumentoRepository.deleteById(idTipoDocumento);
            return true;
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al eliminar tipo de documento: " + e.getMessage()
                    + "\nNota: Si el tipo de documento tiene usuarios asociados, primero debes eliminarlos.");
            return false;
        }
    }

    /* ===================== LISTAR TODOS LOS TIPOS DE DOCUMENTO ===================== */
    public List<TipoDocumento> listarTiposDocumento() {
        try {
            return tipoDocumentoRepository.findAllByOrderByIdTipoDocumentoAsc();
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al listar tipos de documento: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Devuelve el ID del tipo de documento elegido, o 0 si no es un tipo que exista.
     * (Antes era el metodo estatico RegisterServlet.tipoDocumento, que tambien usaba RegistroGoogleServlet.)
     */
    public int tipoDocumento(String valor) {
        try {
            int id = Integer.parseInt(valor == null ? "" : valor.trim());
            return consultarTipoDocumento(id) != null ? id : 0;
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
