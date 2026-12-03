package com.soem.soem_actualizado.controller;

import com.soem.soem_actualizado.entity.Usuario;
import com.soem.soem_actualizado.seguridad.GoogleServicio;
import com.soem.soem_actualizado.seguridad.InicioSesion;
import com.soem.soem_actualizado.seguridad.LimiteIntentos;
import com.soem.soem_actualizado.seguridad.SeguridadAplicacion;
import com.soem.soem_actualizado.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

/** Inicio de sesion. Reemplaza a Servlets.LoginServlet (@WebServlet("/login")). */
@Controller
public class LoginController {

    private final UsuarioService usuarioService;
    private final SeguridadAplicacion seguridadAplicacion;
    private final LimiteIntentos limiteIntentos;
    private final InicioSesion inicioSesion;
    private final GoogleServicio googleServicio;

    public LoginController(UsuarioService usuarioService,
                           SeguridadAplicacion seguridadAplicacion,
                           LimiteIntentos limiteIntentos,
                           InicioSesion inicioSesion,
                           GoogleServicio googleServicio) {
        this.usuarioService = usuarioService;
        this.seguridadAplicacion = seguridadAplicacion;
        this.limiteIntentos = limiteIntentos;
        this.inicioSesion = inicioSesion;
        this.googleServicio = googleServicio;
    }

    /** En NetBeans, al ejecutar, se abria /login.jsp, que redirigia a /login. Se conserva esa direccion. */
    @GetMapping("/login.jsp")
    public String loginJsp() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String mostrarLogin(@RequestParam(value = "google", required = false) String google,
                               HttpServletRequest req, Model model) {
        seguridadAplicacion.csrf(req.getSession());
        if ("error".equals(google)) model.addAttribute("error", "No se pudo iniciar sesión con Google. Intenta de nuevo.");
        else if ("off".equals(google)) model.addAttribute("error", "El inicio de sesión con Google todavía no está configurado.");
        return mostrar(model);
    }

    @PostMapping("/login")
    public String iniciarSesion(@RequestParam(value = "correo", required = false) String correo,
                                @RequestParam(value = "contrasena", required = false) String clave,
                                HttpServletRequest req, Model model) {
        if (!seguridadAplicacion.csrfValido(req)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solicitud no válida");
        }
        String correoNormal = correo == null ? "" : correo.trim().toLowerCase();
        String ip = req.getRemoteAddr();
        // Si hay demasiados intentos fallidos recientes, ni siquiera se revisa la contraseña.
        long minutos = limiteIntentos.minutosBloqueado(correoNormal, ip);
        if (minutos > 0) {
            model.addAttribute("error", "Demasiados intentos fallidos. Intenta de nuevo en " + limiteIntentos.textoMinutos(minutos));
            return mostrar(model);
        }
        Usuario u = usuarioService.consultarUsuarioPorCorreo(correoNormal);
        if (u == null || !seguridadAplicacion.verificarPassword(clave, u.getContrasena())) {
            limiteIntentos.registrarFallo(correoNormal, ip);
            model.addAttribute("error", "Credenciales inválidas.");
            return mostrar(model);
        }
        limiteIntentos.registrarExito(correoNormal);
        return "redirect:" + inicioSesion.iniciar(req, u);
    }

    private String mostrar(Model model) {
        model.addAttribute("googleActivo", googleServicio.activo());
        return "login";
    }
}
