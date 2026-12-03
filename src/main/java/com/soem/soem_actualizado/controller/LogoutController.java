package com.soem.soem_actualizado.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Cierra la sesion. Reemplaza a Servlets.LogoutServlet (@WebServlet("/logout")). */
@Controller
public class LogoutController {

    public LogoutController() {
    }

    @GetMapping("/logout")
    public String logout(HttpServletRequest request) {
        // Obtener la sesión actual
        HttpSession sesion = request.getSession(false);

        if (sesion != null) {
            // Invalidar la sesión
            sesion.invalidate();
        }

        // Redirigir al home
        return "redirect:/home";
    }
}
