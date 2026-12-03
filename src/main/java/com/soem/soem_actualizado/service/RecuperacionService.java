package com.soem.soem_actualizado.service;

import com.soem.soem_actualizado.repository.RecuperacionContrasenaRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionException;

/**
 * Tabla Recuperacion_Contrasena ("¿Olvidaste tu contraseña?"). Reemplaza a Controlador.RecuperacionDAO.
 *
 * 1) Se crea un codigo aleatorio y se envia por correo dentro de un enlace.
 * 2) En la base de datos solo se guarda el SHA-256 del codigo (si alguien roba la
 *    base de datos, no puede usar los enlaces).
 * 3) El enlace vence a los 30 minutos y sirve UNA sola vez.
 * 4) Al pedir un enlace nuevo o cambiar la contraseña, los enlaces anteriores se anulan.
 */
@Service
public class RecuperacionService {

    public static final int MINUTOS_VALIDEZ = 30;
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private final RecuperacionContrasenaRepository recuperacionRepository;

    public RecuperacionService(RecuperacionContrasenaRepository recuperacionRepository) {
        this.recuperacionRepository = recuperacionRepository;
    }

    /** Anula los enlaces anteriores del usuario, crea uno nuevo y devuelve el codigo (para el correo). */
    public String crearEnlace(int idUsuario) {
        byte[] bytes = new byte[32];
        ALEATORIO.nextBytes(bytes);
        String codigo = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        try {
            recuperacionRepository.anularEnlaces(idUsuario);
            recuperacionRepository.crear(idUsuario, sha256(codigo));
            return codigo;
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al crear enlace de recuperacion: " + e.getMessage());
            return null;
        }
    }

    /** ID del usuario si el enlace existe, no se ha usado y no ha vencido; si no, 0. */
    public int usuarioDelEnlace(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return 0;
        }
        try {
            List<Number> filas = recuperacionRepository.usuarioDelEnlace(sha256(codigo));
            return filas.isEmpty() ? 0 : filas.get(0).intValue();
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al consultar enlace de recuperacion: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Gasta el enlace: lo marca como usado (y anula los demas del usuario).
     * Devuelve el ID del usuario, o 0 si el enlace ya no servia. Si dos peticiones
     * llegan al mismo tiempo, solo una logra marcarlo y la otra recibe 0.
     */
    public int usarEnlace(String codigo) {
        int idUsuario = usuarioDelEnlace(codigo);
        if (idUsuario == 0) {
            return 0;
        }
        try {
            if (recuperacionRepository.marcarUsado(sha256(codigo)) == 0) {
                return 0;
            }
            recuperacionRepository.anularEnlaces(idUsuario);
            return idUsuario;
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al usar enlace de recuperacion: " + e.getMessage());
            return 0;
        }
    }

    private static String sha256(String texto) {
        try {
            byte[] h = MessageDigest.getInstance("SHA-256").digest(texto.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(h);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
