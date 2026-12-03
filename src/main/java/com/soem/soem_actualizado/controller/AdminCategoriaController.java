package com.soem.soem_actualizado.controller;

import com.soem.soem_actualizado.entity.Categoria;
import com.soem.soem_actualizado.seguridad.SeguridadAplicacion;
import com.soem.soem_actualizado.service.CategoriaService;
import com.soem.soem_actualizado.service.ProductoService;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

/** Panel de categorias. Reemplaza a Servlets.AdminCategoriaServlet (@WebServlet("/admin/categorias")). */
@Controller
public class AdminCategoriaController {

    /** @MultipartConfig(maxFileSize = 3 * 1024 * 1024) del Servlet original. */
    private static final long TAMANO_MAXIMO_IMAGEN = 3L * 1024 * 1024;

    private final CategoriaService categoriaService;
    private final ProductoService productoService;
    private final SeguridadAplicacion seguridadAplicacion;
    private final String carpetaSubidas;

    public AdminCategoriaController(CategoriaService categoriaService,
                                    ProductoService productoService,
                                    SeguridadAplicacion seguridadAplicacion,
                                    @Value("${soem.carpeta-subidas}") String carpetaSubidas) {
        this.categoriaService = categoriaService;
        this.productoService = productoService;
        this.seguridadAplicacion = seguridadAplicacion;
        this.carpetaSubidas = carpetaSubidas;
    }

    private boolean admin(HttpServletRequest r) {
        return seguridadAplicacion.tienePermiso(r, "Gestionar categorías");
    }

    @GetMapping("/admin/categorias")
    public String ver(HttpServletRequest req, Model model) {
        if (!admin(req)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        model.addAttribute("categorias", categoriaService.listarCategorias());
        String editarId = req.getParameter("editar");
        if (editarId != null) {
            try {
                model.addAttribute("editando", categoriaService.consultarCategoria(Integer.parseInt(editarId)));
            } catch (NumberFormatException ignorado) { }
        }
        return "admin_categorias";
    }

    @PostMapping("/admin/categorias")
    public String accion(@RequestParam(value = "imagen", required = false) MultipartFile imagen,
                         HttpServletRequest req, Model model) throws IOException {
        if (!admin(req)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        if (!seguridadAplicacion.csrfValido(req)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        String accion = req.getParameter("action");
        try {
            if ("crear".equals(accion)) {
                Categoria c = leerFormulario(req, new Categoria());
                if (c.getNombreCategoria().isBlank()) throw new IllegalArgumentException("El nombre es obligatorio.");
                c.setImagenUrl(subirImagenSiViene(imagen, null));
                boolean creada = categoriaService.insertarCategoria(c);
                model.addAttribute(creada ? "exito" : "error", creada ? "Categoría creada." : "No fue posible crear la categoría.");
            } else if ("actualizar".equals(accion)) {
                int id = Integer.parseInt(req.getParameter("id"));
                Categoria existente = categoriaService.consultarCategoria(id);
                if (existente == null) throw new IllegalArgumentException("La categoría no existe.");
                Categoria c = leerFormulario(req, new Categoria());
                c.setIdCategoria(id);
                if (c.getNombreCategoria().isBlank()) throw new IllegalArgumentException("El nombre es obligatorio.");
                c.setImagenUrl(subirImagenSiViene(imagen, existente.getImagenUrl()));
                boolean ok = categoriaService.actualizarCategoria(c);
                model.addAttribute(ok ? "exito" : "error", ok ? "Categoría actualizada." : "No fue posible actualizar la categoría.");
            } else if ("eliminar".equals(accion)) {
                int id = Integer.parseInt(req.getParameter("id"));
                if (productoService.consultarProductosPorCategoria(id).size() > 0) {
                    model.addAttribute("error", "No se puede eliminar: la categoría tiene productos asociados.");
                } else {
                    boolean ok = categoriaService.eliminarCategoria(id);
                    model.addAttribute(ok ? "exito" : "error", ok ? "Categoría eliminada." : "No fue posible eliminar la categoría.");
                }
            }
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage() != null ? ex.getMessage() : "Datos inválidos.");
        }
        return ver(req, model);
    }

    private Categoria leerFormulario(HttpServletRequest req, Categoria c) {
        c.setNombreCategoria(limpiar(req.getParameter("nombre")));
        c.setDescripcion(limpiar(req.getParameter("descripcion")));
        String estado = req.getParameter("estado");
        c.setEstado("Inactivo".equals(estado) ? "Inactivo" : "Activo");
        return c;
    }

    private String subirImagenSiViene(MultipartFile parte, String imagenActual) throws IOException {
        if (parte == null || parte.isEmpty()) return imagenActual;
        if (parte.getSize() > TAMANO_MAXIMO_IMAGEN) {
            // En NetBeans el servidor rechazaba el archivo (error 500); aqui pasa lo mismo.
            throw new IllegalStateException("La imagen de la categoría supera 3 MB.");
        }
        String nombreOriginal = parte.getOriginalFilename();
        String extension = "";
        if (nombreOriginal != null && nombreOriginal.contains(".")) {
            extension = nombreOriginal.substring(nombreOriginal.lastIndexOf('.')).toLowerCase();
        }
        if (!extension.matches("\\.(jpg|jpeg|png|webp|gif)")) {
            throw new IllegalArgumentException("Formato de imagen no permitido (usa jpg, png, webp o gif).");
        }
        String nombreArchivo = UUID.randomUUID() + extension;
        Path carpeta = Paths.get(carpetaSubidas, "assets", "categorias");
        if (!Files.exists(carpeta)) Files.createDirectories(carpeta);
        try (InputStream entrada = parte.getInputStream()) {
            Files.copy(entrada, carpeta.resolve(nombreArchivo));
        }
        return "assets/categorias/" + nombreArchivo;
    }

    private String limpiar(String v) {
        return v == null ? "" : v.trim();
    }
}
