package com.soem.soem_actualizado.repository;

import com.soem.soem_actualizado.entity.Roles;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Acceso a la tabla Roles (antes: Controlador.RolesDAO). */
@Repository
public interface RolesRepository extends JpaRepository<Roles, Integer> {

    /** SELECT ... FROM Roles ORDER BY id_rol */
    List<Roles> findAllByOrderByIdRolAsc();
}
