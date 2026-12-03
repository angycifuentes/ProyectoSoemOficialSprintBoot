package com.soem.soem_actualizado.controller;

import com.soem.soem_actualizado.entity.Usuario;
import com.soem.soem_actualizado.seguridad.GoogleServicio;
import com.soem.soem_actualizado.seguridad.GoogleServicio.PerfilGoogle;
import com.soem.soem_actualizado.seguridad.InicioSesion;
import com.soem.soem_actualizado.seguridad.UrlPublica;
import com.soem.soem_actualizado.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * "Continuar con Google". Reemplaza a Servlets.GoogleLoginServlet.
 *   /login/google           -> manda a la persona a Google
 *   /login/google/callback  -> Google la devuelve aqui
 * Si la persona es nueva, la manda a /registro-google (RegistroGoogleController)
 * para que complete su documento.
 */
@Controller
public class GoogleLoginController {

    public static final String SESION_ESTADO = "googleEstado";
    public static final String SESION_PERFIL = "googlePerfilPendiente";

    private final GoogleServicio googleServicio;
    private final UsuarioService usuarioService;
    private final InicioSesion inicioSesion;
    private final UrlPublica urlPublica;

    public GoogleLoginController(GoogleServicio googleServicio,
                                 UsuarioService usuarioService,
                                 InicioSesion inicioSesion,
                                 UrlPublica urlPublica) {
        this.googleServicio = googleServicio;
        this.usuarioService = usuarioService;
        this.inicioSesion = inicioSesion;
        this.urlPublica = urlPublica;
    }

    @GetMapping("/login/google")
    public String irAGoogle(HttpServletRequest req) {
        if (!googleServicio.activo()) {
            return "redirect:/login?google=off";
        }
        // "state": codigo aleatorio que Google nos devuelve igual. Asi sabemos que la
        // respuesta viene de un login que empezo en ESTA sesion (proteccion CSRF).
        String estado = GoogleServicio.aleatorio(24);
        req.getSession(true).setAttribute(SESION_ESTADO, estado);
        return "redirect:" + googleServicio.urlAutorizacion(direccionRegreso(req), estado);
    }

    @GetMapping("/login/google/callback")
    public String regresoDeGoogle(@RequestParam(value = "code", required = false) String code,
                                  @RequestParam(value = "state", required = false) String estado,
                                  @RequestParam(value = "error", required = false) String error,
                                  HttpServletRequest req) {
        HttpSession sesion = req.getSession(false);
        String esperado = sesion == null ? null : (String) sesion.getAttribute(SESION_ESTADO);
        if (sesion != null) sesion.removeAttribute(SESION_ESTADO);
        if (error != null || code == null || esperado == null || estado == null
                || !MessageDigest.isEqual(esperado.getBytes(StandardCharsets.UTF_8), estado.getBytes(StandardCharsets.UTF_8))) {
            return "redirect:/login?google=error";
        }
        PerfilGoogle perfil = googleServicio.obtenerPerfil(code, direccionRegreso(req));
        if (perfil == null || !perfil.isCorreoVerificado()) {
            return "redirect:/login?google=error";
        }
        Usuario existente = usuarioService.consultarUsuarioPorCorreo(perfil.getCorreo());
        if (existente != null) {
            return "redirect:" + inicioSesion.iniciar(req, existente);
        }
        // Persona nueva: falta su documento (es obligatorio en la tienda).
        req.getSession(true).setAttribute(SESION_PERFIL, perfil);
        return "redirect:/registro-google";
    }

    /** Debe ser EXACTAMENTE la misma direccion registrada en Google Cloud. */
    private String direccionRegreso(HttpServletRequest req) {
        return urlPublica.base(req) + "/login/google/callback";
    }
}
