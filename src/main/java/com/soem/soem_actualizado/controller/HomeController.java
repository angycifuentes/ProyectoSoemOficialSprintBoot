package com.soem.soem_actualizado.controller;

import com.soem.soem_actualizado.config.FormatoVista;
import com.soem.soem_actualizado.entity.Categoria;
import com.soem.soem_actualizado.entity.Producto;
import com.soem.soem_actualizado.seguridad.Util;
import com.soem.soem_actualizado.service.CategoriaService;
import com.soem.soem_actualizado.service.ProductoService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Pagina de inicio y busqueda. Reemplaza a Servlets.HomeServlet (@WebServlet({"/home", "/index"})).
 *
 * En un Servlet se hacia request.setAttribute("x", valor) y luego forward al JSP.
 * En Spring se hace model.addAttribute("x", valor) y se devuelve el nombre de la
 * plantilla ("home" = src/main/resources/templates/home.html).
 */
@Controller
public class HomeController {

    private final CategoriaService categoriaService;
    private final ProductoService productoService;
    private final FormatoVista formato;

    public HomeController(CategoriaService categoriaService, ProductoService productoService, FormatoVista formato) {
        this.categoriaService = categoriaService;
        this.productoService = productoService;
        this.formato = formato;
    }

    @GetMapping({"/home", "/index"})
    public String home(HttpServletRequest request, Model model) {

        // Obtener categorías
        List<Categoria> categorias = categoriaService.listarCategorias();
        model.addAttribute("categorias", categorias);

        // Obtener productos destacados
        List<Producto> productosDestacados = productoService.listarProductosPorEstado("Activo");
        model.addAttribute("productosDestacados", productosDestacados);

        String termino = Util.parametroUtf8(request, "q");
        if (termino != null && !termino.isBlank()) {
            String buscado = Util.normalizarBusqueda(termino.trim());
            List<Producto> resultados = new ArrayList<>();
            for (Producto p : productosDestacados) {
                if (p.getNombreProducto() != null && Util.normalizarBusqueda(p.getNombreProducto()).contains(buscado)) {
                    resultados.add(p);
                }
            }
            model.addAttribute("resultadosBusqueda", resultados);
        } else {
            List<Producto> ofertas = new ArrayList<>();
            int maxDescuento = 0;
            for (Producto p : productosDestacados) {
                if (p.getPrecioOferta() != null) {
                    ofertas.add(p);
                    int descuento = formato.descuento(p);
                    if (descuento > maxDescuento) maxDescuento = descuento;
                }
            }
            model.addAttribute("ofertas", ofertas);
            model.addAttribute("maxDescuento", maxDescuento);
        }

        /* ---- Lo que home.jsp calculaba dentro de la vista ---- */
        model.addAttribute("termino", termino);
        model.addAttribute("hayBusqueda", termino != null && !termino.isBlank());
        Categoria catHombres = null, catMujeres = null;
        for (Categoria c : categorias) {
            String n = c.getNombreCategoria() == null ? "" : c.getNombreCategoria().toLowerCase();
            if (n.contains("hombre")) catHombres = c;
            else if (n.contains("mujer")) catMujeres = c;
        }
        model.addAttribute("catHombres", catHombres);
        model.addAttribute("catMujeres", catMujeres);
        List<Producto> tira = productosDestacados.size() > 6 ? productosDestacados.subList(0, 6) : productosDestacados;
        model.addAttribute("tira", tira);

        // Redirigir a la vista
        return "home";
    }
}
