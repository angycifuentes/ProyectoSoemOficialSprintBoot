package com.soem.soem_actualizado.service;

import com.soem.soem_actualizado.entity.SubCategoria;
import com.soem.soem_actualizado.repository.SubCategoriaRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionException;

/** Subcategorias. Antes era el metodo privado AdminProductoServlet.listarSubCategorias() con SQL directo. */
@Service
public class SubCategoriaService {

    private final SubCategoriaRepository subCategoriaRepository;

    public SubCategoriaService(SubCategoriaRepository subCategoriaRepository) {
        this.subCategoriaRepository = subCategoriaRepository;
    }

    /** Todas las subcategorias ordenadas por categoria y nombre. Si falla, lista vacia (el formulario sigue funcionando). */
    public List<SubCategoria> listarSubCategorias() {
        try {
            return subCategoriaRepository.findAllByOrderByCategoriaIdCategoriaAscNombreSubcategoriaAsc();
        } catch (DataAccessException | TransactionException ex) {
            return new ArrayList<>();
        }
    }
}
