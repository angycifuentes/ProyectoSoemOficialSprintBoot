package com.soem.soem_actualizado.service;

import com.soem.soem_actualizado.entity.Usuario;
import com.soem.soem_actualizado.repository.UsuarioRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionException;

/** Logica de usuarios. Reemplaza a Controlador.UsuarioDAO. */
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public boolean insertarUsuario(Usuario u) {
        try {
            u.setIdUsuario(null);
            // Igual que el DAO: si no viene rol se usa 2 (Cliente) y si no viene tipo de documento se usa 1 (CC).
            if (u.getRolesIdRol() == 0) u.setRolesIdRol(2);
            if (u.getTipoDocumentoIdTipoDocumento() == 0) u.setTipoDocumentoIdTipoDocumento(1);
            usuarioRepository.save(u);
            return true;
        } catch (DataAccessException | TransactionException e) {
            return false;
        }
    }

    public Usuario consultarUsuario(String documento) {
        try {
            return usuarioRepository.findByNumeroDocumento(documento).orElse(null);
        } catch (DataAccessException | TransactionException e) {
            return null;
        }
    }

    public Usuario consultarUsuarioPorCorreo(String correo) {
        try {
            return usuarioRepository.findByCorreo(correo).orElse(null);
        } catch (DataAccessException | TransactionException e) {
            return null;
        }
    }

    /** Usuario por id (lo usa el perfil; antes TiendaDAO.perfil(id)). */
    public Usuario consultarUsuarioPorId(int idUsuario) {
        try {
            return usuarioRepository.findById(idUsuario).orElse(null);
        } catch (DataAccessException | TransactionException e) {
            return null;
        }
    }

    public List<Usuario> listarUsuarios() {
        try {
            return new ArrayList<>(usuarioRepository.findAll());
        } catch (DataAccessException | TransactionException e) {
            return new ArrayList<>();
        }
    }

    public boolean actualizarUsuario(Usuario u) {
        return guardar(u);
    }

    public boolean modificarUsuario(Usuario u) {
        return guardar(u);
    }

    private boolean guardar(Usuario u) {
        try {
            return usuarioRepository.actualizarDatos(u.getNombreUsuario(), u.getApellidoUsuario(), u.getNumeroDocumento(),
                    u.getTelefono(), u.getCorreo(), u.getDireccion(), u.getFechaNacimiento(), u.getAutorizacionDatos(),
                    u.getTipoDocumentoIdTipoDocumento(), u.getIdUsuario()) > 0;
        } catch (DataAccessException | TransactionException e) {
            return false;
        }
    }

    public boolean eliminarUsuario(int id) {
        try {
            if (!usuarioRepository.existsById(id)) {
                return false;
            }
            usuarioRepository.deleteById(id);
            return true;
        } catch (DataAccessException | TransactionException e) {
            return false;
        }
    }

    public boolean cambiarRol(int idUsuario, int nuevoRolId) {
        try {
            return usuarioRepository.cambiarRol(idUsuario, nuevoRolId) > 0;
        } catch (DataAccessException | TransactionException e) {
            return false;
        }
    }

    /** Guarda una nueva contraseña (ya cifrada con PBKDF2). La usa "Recuperar contraseña". */
    public boolean cambiarContrasena(int idUsuario, String hashNuevo) {
        try {
            return usuarioRepository.cambiarContrasena(idUsuario, hashNuevo) > 0;
        } catch (DataAccessException | TransactionException e) {
            return false;
        }
    }
}
