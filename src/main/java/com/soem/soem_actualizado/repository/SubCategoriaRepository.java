package com.soem.soem_actualizado.repository;

import com.soem.soem_actualizado.entity.SubCategoria;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Acceso a la tabla SubCategoria (antes: el SQL directo dentro de AdminProductoServlet.listarSubCategorias()). */
@Repository
public interface SubCategoriaRepository extends JpaRepository<SubCategoria, Integer> {

    /** SELECT ... FROM SubCategoria ORDER BY Categoria_id_categoria, nombre_subcategoria */
    List<SubCategoria> findAllByOrderByCategoriaIdCategoriaAscNombreSubcategoriaAsc();
}
