package com.soem.soem_actualizado.controller;

import com.soem.soem_actualizado.entity.Categoria;
import com.soem.soem_actualizado.entity.Producto;
import com.soem.soem_actualizado.service.CategoriaService;
import com.soem.soem_actualizado.service.ProductoService;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Productos de una categoria. Reemplaza a Servlets.CategoriaServlet (@WebServlet("/categoria")). */
@Controller
public class CategoriaController {

    private final CategoriaService categoriaService;
    private final ProductoService productoService;

    public CategoriaController(CategoriaService categoriaService, ProductoService productoService) {
        this.categoriaService = categoriaService;
        this.productoService = productoService;
    }

    @GetMapping("/categoria")
    public String categoria(@RequestParam(value = "id", required = false) String idCategoriaStr, Model model) {

        if (idCategoriaStr == null || idCategoriaStr.isEmpty()) {
            return "redirect:/home";
        }

        try {
            int idCategoria = Integer.parseInt(idCategoriaStr);

            // Obtener información de la categoría
            Categoria categoria = categoriaService.consultarCategoria(idCategoria);

            if (categoria != null) {
                model.addAttribute("categoria", categoria);

                // Obtener productos de esta categoría
                List<Producto> productos = productoService.consultarProductosPorCategoria(idCategoria);
                // Solo productos activos, igual que la pagina de inicio (los inactivos no tienen foto
                // y no se venden; siguen visibles en el panel de administracion).
                productos.removeIf(p -> !"Activo".equals(p.getEstado()));
                model.addAttribute("productos", productos);

                return "categoria";
            } else {
                return "redirect:/home";
            }
        } catch (NumberFormatException e) {
            return "redirect:/home";
        }
    }
}
