package com.soem.soem_actualizado.repository;

import com.soem.soem_actualizado.entity.RolesHasPermisos;
import com.soem.soem_actualizado.entity.RolesHasPermisosId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/** Acceso a la tabla Roles_Has_Permisos (antes: Controlador.RolesHasPermisosDAO). */
@Repository
public interface RolesHasPermisosRepository extends JpaRepository<RolesHasPermisos, RolesHasPermisosId> {

    /** Mismo INSERT IGNORE de RolesHasPermisosDAO.insertarRolesHasPermisos(...). */
    @Modifying
    @Transactional
    @Query(value = "INSERT IGNORE INTO Roles_Has_Permisos (Roles_id_rol, Permisos_id_permiso) VALUES (:idRol, :idPermiso)",
            nativeQuery = true)
    int insertar(@Param("idRol") int idRol, @Param("idPermiso") int idPermiso);

    /** DELETE FROM Roles_Has_Permisos WHERE Roles_id_rol = ? AND Permisos_id_permiso = ? */
    @Modifying
    @Transactional
    @Query("DELETE FROM RolesHasPermisos r WHERE r.rolesIdRol = :idRol AND r.permisosIdPermiso = :idPermiso")
    int eliminar(@Param("idRol") int idRol, @Param("idPermiso") int idPermiso);

    /** SELECT ... FROM Roles_Has_Permisos WHERE Roles_id_rol = ? */
    List<RolesHasPermisos> findByRolesIdRol(int rolesIdRol);
}
