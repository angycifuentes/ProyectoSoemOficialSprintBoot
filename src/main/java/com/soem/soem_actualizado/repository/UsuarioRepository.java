package com.soem.soem_actualizado.repository;

import com.soem.soem_actualizado.entity.Usuario;
import java.sql.Date;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/** Acceso a la tabla Usuario (antes: Controlador.UsuarioDAO y parte de TiendaDAO). */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    /** SELECT ... FROM Usuario WHERE correo = ? */
    Optional<Usuario> findByCorreo(String correo);

    /** SELECT ... FROM Usuario WHERE Numero_Documento = ? */
    Optional<Usuario> findByNumeroDocumento(String numeroDocumento);

    /** Mismo UPDATE de UsuarioDAO.guardar(...) (no toca contraseña ni rol). */
    @Modifying
    @Transactional
    @Query("UPDATE Usuario u SET u.nombreUsuario = :nombre, u.apellidoUsuario = :apellido, "
            + "u.numeroDocumento = :documento, u.telefono = :telefono, u.correo = :correo, u.direccion = :direccion, "
            + "u.fechaNacimiento = :fechaNacimiento, u.autorizacionDatos = :autorizacion, "
            + "u.tipoDocumentoIdTipoDocumento = :tipoDocumento WHERE u.idUsuario = :id")
    int actualizarDatos(@Param("nombre") String nombre,
                        @Param("apellido") String apellido,
                        @Param("documento") String documento,
                        @Param("telefono") String telefono,
                        @Param("correo") String correo,
                        @Param("direccion") String direccion,
                        @Param("fechaNacimiento") Date fechaNacimiento,
                        @Param("autorizacion") String autorizacion,
                        @Param("tipoDocumento") int tipoDocumento,
                        @Param("id") int id);

    /** UPDATE Usuario SET Roles_id_rol = ? WHERE id_Usuario = ? (UsuarioDAO.cambiarRol) */
    @Modifying
    @Transactional
    @Query("UPDATE Usuario u SET u.rolesIdRol = :rolId WHERE u.idUsuario = :id")
    int cambiarRol(@Param("id") int id, @Param("rolId") int rolId);

    /** UPDATE Usuario SET Contrasena = ? WHERE id_Usuario = ? (UsuarioDAO.cambiarContrasena) */
    @Modifying
    @Transactional
    @Query("UPDATE Usuario u SET u.contrasena = :hash WHERE u.idUsuario = :id")
    int cambiarContrasena(@Param("id") int id, @Param("hash") String hash);

    /** UPDATE Usuario SET Nombre_Usuario=?, Apellido_Usuario=?, Telefono=?, Direccion=? WHERE id_Usuario=? (TiendaDAO.actualizarPerfil) */
    @Modifying
    @Transactional
    @Query("UPDATE Usuario u SET u.nombreUsuario = :nombre, u.apellidoUsuario = :apellido, "
            + "u.telefono = :telefono, u.direccion = :direccion WHERE u.idUsuario = :id")
    int actualizarPerfil(@Param("id") int id, @Param("nombre") String nombre, @Param("apellido") String apellido,
                         @Param("telefono") String telefono, @Param("direccion") String direccion);
}
