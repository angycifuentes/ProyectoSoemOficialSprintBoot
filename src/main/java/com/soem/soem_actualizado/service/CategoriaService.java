package com.soem.soem_actualizado.service;

import com.soem.soem_actualizado.entity.Categoria;
import com.soem.soem_actualizado.repository.CategoriaRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionException;

/** Logica de categorias. Reemplaza a Controlador.CategoriaDAO. */
@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    /* ===================== INSERTAR CATEGORIA ===================== */
    public boolean insertarCategoria(Categoria miCategoria) {
        try {
            miCategoria.setIdCategoria(null);
            categoriaRepository.save(miCategoria);
            return true;
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al insertar categoria: " + e.getMessage());
            return false;
        }
    }

    /* ===================== CONSULTAR CATEGORIA ===================== */
    public Categoria consultarCategoria(int idCategoria) {
        try {
            return categoriaRepository.findById(idCategoria).orElse(null);
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al consultar categoria: " + e.getMessage());
            return null;
        }
    }

    /* ===================== ACTUALIZAR CATEGORIA ===================== */
    public boolean actualizarCategoria(Categoria miCategoria) {
        try {
            if (miCategoria.getIdCategoria() == null || !categoriaRepository.existsById(miCategoria.getIdCategoria())) {
                return false;
            }
            categoriaRepository.save(miCategoria);
            return true;
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al actualizar categoria: " + e.getMessage());
            return false;
        }
    }

    /* ===================== MODIFICAR CATEGORIA ===================== */
    public boolean modificarCategoria(Categoria miCategoria) {
        return actualizarCategoria(miCategoria);
    }

    /* ===================== ELIMINAR CATEGORIA ===================== */
    public boolean eliminarCategoria(int idCategoria) {
        try {
            if (!categoriaRepository.existsById(idCategoria)) {
                return false;
            }
            categoriaRepository.deleteById(idCategoria);
            return true;
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al eliminar categoria: " + e.getMessage()
                    + "\nNota: Si la categoria tiene productos asociados, primero debes eliminarlos.");
            return false;
        }
    }

    /* ===================== LISTAR TODAS LAS CATEGORIAS ===================== */
    public List<Categoria> listarCategorias() {
        try {
            return categoriaRepository.findAll();
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al listar categorias: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
