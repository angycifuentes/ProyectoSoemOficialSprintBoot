package com.soem.soem_actualizado.repository;

import com.soem.soem_actualizado.entity.RecuperacionContrasena;
import com.soem.soem_actualizado.service.RecuperacionService;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Acceso a la tabla Recuperacion_Contrasena (antes: Controlador.RecuperacionDAO).
 * Se usan las MISMAS sentencias SQL del DAO (con NOW() y DATE_ADD de MySQL)
 * para que el vencimiento de los enlaces funcione exactamente igual.
 */
@Repository
public interface RecuperacionContrasenaRepository extends JpaRepository<RecuperacionContrasena, Integer> {

    /** INSERT con fecha_expira = ahora + 30 minutos. */
    @Modifying
    @Transactional
    @Query(value = "INSERT INTO Recuperacion_Contrasena (Usuario_id_Usuario, token_hash, fecha_expira) "
            + "VALUES (:idUsuario, :tokenHash, DATE_ADD(NOW(), INTERVAL " + RecuperacionService.MINUTOS_VALIDEZ + " MINUTE))",
            nativeQuery = true)
    int crear(@Param("idUsuario") int idUsuario, @Param("tokenHash") String tokenHash);

    /** ID del usuario si el enlace existe, no se ha usado y no ha vencido. */
    @Query(value = "SELECT Usuario_id_Usuario FROM Recuperacion_Contrasena "
            + "WHERE token_hash = :tokenHash AND usado = 0 AND fecha_expira > NOW()",
            nativeQuery = true)
    List<Number> usuarioDelEnlace(@Param("tokenHash") String tokenHash);

    /** Marca el enlace como usado (solo si todavia servia). */
    @Modifying
    @Transactional
    @Query(value = "UPDATE Recuperacion_Contrasena SET usado = 1 "
            + "WHERE token_hash = :tokenHash AND usado = 0 AND fecha_expira > NOW()",
            nativeQuery = true)
    int marcarUsado(@Param("tokenHash") String tokenHash);

    /** Anula todos los enlaces pendientes de un usuario. */
    @Modifying
    @Transactional
    @Query(value = "UPDATE Recuperacion_Contrasena SET usado = 1 WHERE Usuario_id_Usuario = :idUsuario AND usado = 0",
            nativeQuery = true)
    int anularEnlaces(@Param("idUsuario") int idUsuario);
}
