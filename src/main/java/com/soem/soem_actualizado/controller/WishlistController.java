package com.soem.soem_actualizado.controller;

import com.soem.soem_actualizado.seguridad.SeguridadAplicacion;
import com.soem.soem_actualizado.service.TiendaService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

/** Lista de deseos (favoritos). Reemplaza a Servlets.WishlistServlet (@WebServlet("/wishlist")). */
@Controller
public class WishlistController {

    private final TiendaService tiendaService;
    private final SeguridadAplicacion seguridadAplicacion;

    public WishlistController(TiendaService tiendaService, SeguridadAplicacion seguridadAplicacion) {
        this.tiendaService = tiendaService;
        this.seguridadAplicacion = seguridadAplicacion;
    }

    @GetMapping("/wishlist")
    public String verDeseos(HttpServletRequest req, Model model) {
        Integer id = (Integer) req.getSession().getAttribute("usuarioId");
        if (id == null) {
            return "redirect:/login";
        }
        model.addAttribute("deseosLista", tiendaService.deseos(id));
        return "wishlist";
    }

    /**
     * Agregar o quitar un favorito. El metodo es void y usa res.sendRedirect(...) directamente,
     * exactamente como el Servlet, porque "redir" ya trae la ruta completa de la pagina de origen.
     */
    @PostMapping("/wishlist")
    public void cambiarDeseo(HttpServletRequest req, HttpServletResponse res) throws IOException {
        Integer id = (Integer) req.getSession().getAttribute("usuarioId");
        String ctx = req.getContextPath();
        if (id == null) {
            res.sendRedirect(ctx + "/login");
            return;
        }
        if (!seguridadAplicacion.csrfValido(req)) {
            res.sendError(403);
            return;
        }
        int p = parse(req.getParameter("productoId"));
        if ("remove".equals(req.getParameter("action"))) tiendaService.eliminarDeseo(id, p);
        else tiendaService.agregarDeseo(id, p);
        String redir = req.getParameter("redir");
        // "//" se rechaza porque, con la aplicacion en la raiz (ctx = ""), "//otro-sitio.com" tambien empieza por "/".
        boolean redirValido = redir != null && redir.startsWith(ctx + "/") && !redir.startsWith("//");
        res.sendRedirect(redirValido ? redir : ctx + "/wishlist");
    }

    private int parse(String v) {
        try {
            return Integer.parseInt(v);
        } catch (Exception e) {
            return 0;
        }
    }
}
