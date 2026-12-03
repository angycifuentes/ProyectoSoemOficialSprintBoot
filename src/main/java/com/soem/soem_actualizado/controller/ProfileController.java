package com.soem.soem_actualizado.controller;

import com.soem.soem_actualizado.seguridad.SeguridadAplicacion;
import com.soem.soem_actualizado.service.TiendaService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

/** Perfil del cliente. Reemplaza a Servlets.ProfileServlet (@WebServlet("/profile")). */
@Controller
public class ProfileController {

    private final TiendaService tiendaService;
    private final SeguridadAplicacion seguridadAplicacion;

    public ProfileController(TiendaService tiendaService, SeguridadAplicacion seguridadAplicacion) {
        this.tiendaService = tiendaService;
        this.seguridadAplicacion = seguridadAplicacion;
    }

    @GetMapping("/profile")
    public String verPerfil(HttpServletRequest req, Model model) {
        Integer id = (Integer) req.getSession().getAttribute("usuarioId");
        if (id == null) {
            return "redirect:/login";
        }
        model.addAttribute("perfil", tiendaService.perfil(id));
        return "profile";
    }

    @PostMapping("/profile")
    public String actualizarPerfil(HttpServletRequest req, Model model) {
        Integer id = (Integer) req.getSession().getAttribute("usuarioId");
        if (id == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        if (!seguridadAplicacion.csrfValido(req)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        String telefono = limpiar(req.getParameter("telefono"));
        if (!telefono.isEmpty() && !telefono.matches("\\d{7,15}")) {
            model.addAttribute("error", "El teléfono solo puede tener números (entre 7 y 15 dígitos).");
            return verPerfil(req, model);
        }
        boolean ok = tiendaService.actualizarPerfil(id, limpiar(req.getParameter("nombre")), limpiar(req.getParameter("apellido")),
                telefono, limpiar(req.getParameter("direccion")));
        req.getSession().setAttribute("usuarioNombre", limpiar(req.getParameter("nombre")));
        model.addAttribute(ok ? "exito" : "error", ok ? "Perfil actualizado." : "No se pudo actualizar el perfil.");
        return verPerfil(req, model);
    }

    private String limpiar(String v) {
        return v == null ? "" : v.trim();
    }
}
