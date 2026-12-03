package com.soem.soem_actualizado.controller;

import com.soem.soem_actualizado.seguridad.SeguridadAplicacion;
import com.soem.soem_actualizado.service.RecuperacionService;
import com.soem.soem_actualizado.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

/**
 * Desde el enlace del correo, la persona escribe su contraseña nueva.
 * Reemplaza a Servlets.RestablecerServlet (@WebServlet("/restablecer")).
 */
@Controller
public class RestablecerController {

    private final RecuperacionService recuperacionService;
    private final UsuarioService usuarioService;
    private final SeguridadAplicacion seguridadAplicacion;

    public RestablecerController(RecuperacionService recuperacionService,
                                 UsuarioService usuarioService,
                                 SeguridadAplicacion seguridadAplicacion) {
        this.recuperacionService = recuperacionService;
        this.usuarioService = usuarioService;
        this.seguridadAplicacion = seguridadAplicacion;
    }

    @GetMapping("/restablecer")
    public String mostrarFormulario(HttpServletRequest req, HttpServletResponse res, Model model) {
        seguridadAplicacion.csrf(req.getSession());
        String token = req.getParameter("token");
        model.addAttribute("token", token);
        model.addAttribute("enlaceValido", recuperacionService.usuarioDelEnlace(token) > 0);
        return mostrar(res);
    }

    @PostMapping("/restablecer")
    public String cambiarContrasena(HttpServletRequest req, HttpServletResponse res, Model model) {
        if (!seguridadAplicacion.csrfValido(req)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solicitud no válida");
        }
        String token = req.getParameter("token"), p = req.getParameter("contrasena"), pc = req.getParameter("confirmarContrasena");
        model.addAttribute("token", token);
        if (p == null || p.length() < 10 || !p.equals(pc)) {
            model.addAttribute("enlaceValido", recuperacionService.usuarioDelEnlace(token) > 0);
            model.addAttribute("error", "La contraseña debe tener al menos 10 caracteres y ser igual en los dos campos.");
            return mostrar(res);
        }
        int idUsuario = recuperacionService.usarEnlace(token);
        if (idUsuario == 0 || !usuarioService.cambiarContrasena(idUsuario, seguridadAplicacion.hashPassword(p))) {
            model.addAttribute("enlaceValido", false);
            return mostrar(res);
        }
        model.addAttribute("listo", true);
        return mostrar(res);
    }

    private String mostrar(HttpServletResponse res) {
        // El enlace lleva el codigo secreto: que el navegador no lo mande a otras paginas.
        res.setHeader("Referrer-Policy", "no-referrer");
        return "restablecer";
    }
}
