package com.soem.soem_actualizado.repository;

import com.soem.soem_actualizado.entity.Unidad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Acceso a la tabla Unidad (antes: Controlador.UnidadDAO). */
@Repository
public interface UnidadRepository extends JpaRepository<Unidad, Integer> {
}
