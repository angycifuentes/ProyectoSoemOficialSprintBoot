package com.soem.soem_actualizado.controller;

import com.soem.soem_actualizado.entity.Usuario;
import com.soem.soem_actualizado.seguridad.CorreoServicio;
import com.soem.soem_actualizado.seguridad.LimiteIntentos;
import com.soem.soem_actualizado.seguridad.SeguridadAplicacion;
import com.soem.soem_actualizado.seguridad.UrlPublica;
import com.soem.soem_actualizado.service.ConfiguracionService;
import com.soem.soem_actualizado.service.RecuperacionService;
import com.soem.soem_actualizado.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

/**
 * "¿Olvidaste tu contraseña?": la persona escribe su correo y recibe un enlace.
 * El enlace lleva a /restablecer (RestablecerController).
 * Reemplaza a Servlets.RecuperarServlet (@WebServlet("/recuperar")).
 */
@Controller
public class RecuperarController {

    private final UsuarioService usuarioService;
    private final RecuperacionService recuperacionService;
    private final ConfiguracionService configuracionService;
    private final CorreoServicio correoServicio;
    private final LimiteIntentos limiteIntentos;
    private final SeguridadAplicacion seguridadAplicacion;
    private final UrlPublica urlPublica;

    public RecuperarController(UsuarioService usuarioService,
                               RecuperacionService recuperacionService,
                               ConfiguracionService configuracionService,
                               CorreoServicio correoServicio,
                               LimiteIntentos limiteIntentos,
                               SeguridadAplicacion seguridadAplicacion,
                               UrlPublica urlPublica) {
        this.usuarioService = usuarioService;
        this.recuperacionService = recuperacionService;
        this.configuracionService = configuracionService;
        this.correoServicio = correoServicio;
        this.limiteIntentos = limiteIntentos;
        this.seguridadAplicacion = seguridadAplicacion;
        this.urlPublica = urlPublica;
    }

    @GetMapping("/recuperar")
    public String mostrar(HttpServletRequest req) {
        seguridadAplicacion.csrf(req.getSession());
        return "recuperar";
    }

    @PostMapping("/recuperar")
    public String enviarEnlace(HttpServletRequest req, Model model) {
        if (!seguridadAplicacion.csrfValido(req)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solicitud no válida");
        }
        String correo = req.getParameter("correo") == null ? "" : req.getParameter("correo").trim().toLowerCase();
        if (!correo.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            model.addAttribute("error", "Escribe un correo válido.");
            return "recuperar";
        }
        // Limite de solicitudes (para que nadie llene de correos la bandeja de otra persona).
        String clave = "recuperar:" + correo;
        String ip = req.getRemoteAddr();
        long minutos = limiteIntentos.minutosBloqueado(clave, ip);
        if (minutos > 0) {
            model.addAttribute("error", "Pediste demasiados enlaces. Intenta de nuevo en " + limiteIntentos.textoMinutos(minutos));
            return "recuperar";
        }
        limiteIntentos.registrarFallo(clave, ip);

        Usuario u = usuarioService.consultarUsuarioPorCorreo(correo);
        if (u != null) {
            String codigo = recuperacionService.crearEnlace(u.getIdUsuario());
            if (codigo != null) {
                String tienda = configuracionService.obtener().getNombreTienda();
                if (tienda == null) tienda = "SOEM Oficial";
                String enlace = urlPublica.base(req) + "/restablecer?token=" + codigo;
                String texto = "Hola " + u.getNombreUsuario() + ",\n\n"
                        + "Recibimos una solicitud para cambiar la contraseña de tu cuenta en " + tienda + ".\n\n"
                        + "Para crear una contraseña nueva, abre este enlace:\n" + enlace + "\n\n"
                        + "El enlace vence en " + RecuperacionService.MINUTOS_VALIDEZ + " minutos y solo se puede usar una vez.\n\n"
                        + "Si tú no pediste este cambio, ignora este correo: tu contraseña sigue igual.\n\n"
                        + "— " + tienda;
                correoServicio.enviarEnSegundoPlano(u.getCorreo(), "Recupera tu contraseña - " + tienda, texto, tienda);
            }
        }
        // Siempre el mismo mensaje: asi no se puede averiguar que correos estan registrados.
        model.addAttribute("exito", "Si ese correo está registrado, te enviamos un enlace para crear una contraseña nueva. "
                + "Revisa tu bandeja de entrada y la carpeta de spam. El enlace vence en " + RecuperacionService.MINUTOS_VALIDEZ + " minutos.");
        return "recuperar";
    }
}
