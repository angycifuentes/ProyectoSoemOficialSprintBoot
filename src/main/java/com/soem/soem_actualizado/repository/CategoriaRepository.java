package com.soem.soem_actualizado.repository;

import com.soem.soem_actualizado.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acceso a la tabla Categoria (antes: las consultas SQL de Controlador.CategoriaDAO).
 *
 * Al extender JpaRepository ya tenemos, sin escribir SQL:
 *   findAll()        -> SELECT ... FROM Categoria
 *   findById(id)     -> SELECT ... FROM Categoria WHERE id_categoria = ?
 *   save(categoria)  -> INSERT o UPDATE
 *   deleteById(id)   -> DELETE FROM Categoria WHERE id_categoria = ?
 *   existsById(id)   -> ¿existe esa categoria?
 */
@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {
}
