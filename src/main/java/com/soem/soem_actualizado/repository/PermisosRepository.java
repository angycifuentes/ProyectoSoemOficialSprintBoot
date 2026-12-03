package com.soem.soem_actualizado.repository;

import com.soem.soem_actualizado.entity.Permisos;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/** Acceso a la tabla Permisos (antes: Controlador.PermisosDAO). */
@Repository
public interface PermisosRepository extends JpaRepository<Permisos, Integer> {

    /** SELECT ... FROM Permisos ORDER BY id_permiso */
    List<Permisos> findAllByOrderByIdPermisoAsc();

    /** Misma consulta de PermisosDAO.rolTienePermiso(...). Devuelve cuantas filas coinciden (0 = no tiene el permiso). */
    @Query(value = "SELECT COUNT(*) FROM Roles_Has_Permisos rp "
            + "JOIN Permisos p ON p.id_permiso = rp.Permisos_id_permiso "
            + "WHERE rp.Roles_id_rol = :rolId AND p.nombre_permiso = :nombrePermiso",
            nativeQuery = true)
    Number contarPermisoDeRol(@Param("rolId") int rolId, @Param("nombrePermiso") String nombrePermiso);

    /** Misma consulta de PermisosDAO.permisosDeRol(rolId): todos los nombre_permiso de un rol. */
    @Query(value = "SELECT p.nombre_permiso FROM Roles_Has_Permisos rp "
            + "JOIN Permisos p ON p.id_permiso = rp.Permisos_id_permiso WHERE rp.Roles_id_rol = :rolId",
            nativeQuery = true)
    List<String> nombresPermisosDeRol(@Param("rolId") int rolId);
}
