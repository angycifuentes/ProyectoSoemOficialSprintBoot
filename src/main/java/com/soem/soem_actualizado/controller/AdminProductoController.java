package com.soem.soem_actualizado.controller;

import com.soem.soem_actualizado.entity.Colores;
import com.soem.soem_actualizado.entity.Producto;
import com.soem.soem_actualizado.entity.ProductosHasColores;
import com.soem.soem_actualizado.entity.Talla;
import com.soem.soem_actualizado.seguridad.SeguridadAplicacion;
import com.soem.soem_actualizado.service.CategoriaService;
import com.soem.soem_actualizado.service.ColoresService;
import com.soem.soem_actualizado.service.ProductoService;
import com.soem.soem_actualizado.service.ProductosHasColoresService;
import com.soem.soem_actualizado.service.SubCategoriaService;
import com.soem.soem_actualizado.service.TallaService;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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

/**
 * Panel de productos. Reemplaza a Servlets.AdminProductoServlet (@WebServlet("/admin/productos")).
 * Misma logica: crear, actualizar, eliminar, variantes por color/talla y filtros.
 */
@Controller
public class AdminProductoController {

    /** Unidades a partir de cada cuantas se muestra "Pocas unidades" (igual que en las vistas). */
    static final int LIMITE_POCAS_UNIDADES = 5;

    private final ProductoService productoService;
    private final CategoriaService categoriaService;
    private final SubCategoriaService subCategoriaService;
    private final TallaService tallaService;
    private final ColoresService coloresService;
    private final ProductosHasColoresService variantesService;
    private final SeguridadAplicacion seguridadAplicacion;
    private final String carpetaSubidas;

    public AdminProductoController(ProductoService productoService,
                                   CategoriaService categoriaService,
                                   SubCategoriaService subCategoriaService,
                                   TallaService tallaService,
                                   ColoresService coloresService,
                                   ProductosHasColoresService variantesService,
                                   SeguridadAplicacion seguridadAplicacion,
                                   @Value("${soem.carpeta-subidas}") String carpetaSubidas) {
        this.productoService = productoService;
        this.categoriaService = categoriaService;
        this.subCategoriaService = subCategoriaService;
        this.tallaService = tallaService;
        this.coloresService = coloresService;
        this.variantesService = variantesService;
        this.seguridadAplicacion = seguridadAplicacion;
        this.carpetaSubidas = carpetaSubidas;
    }

    private boolean admin(HttpServletRequest r) {
        return seguridadAplicacion.tienePermiso(r, "Gestionar productos");
    }

    @GetMapping("/admin/productos")
    public String ver(HttpServletRequest req, Model model) {
        if (!admin(req)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        Integer idEditar = null;
        String editarId = req.getParameter("editar");
        if (editarId != null) {
            try {
                idEditar = Integer.parseInt(editarId);
            } catch (NumberFormatException ignorado) { }
        }
        return mostrarFormulario(req, model, idEditar);
    }

    /** Recarga la lista y, si corresponde, el producto en edición con sus variantes. Común a GET y a las acciones de POST. */
    private String mostrarFormulario(HttpServletRequest req, Model model, Integer idEditar) {
        List<Producto> productos = productoService.listarProductos();
        String filtroCategoria = req.getParameter("categoria");
        String filtroEstado = req.getParameter("estado");
        if (filtroCategoria != null && !filtroCategoria.isBlank()) {
            try {
                int idCategoria = Integer.parseInt(filtroCategoria);
                productos.removeIf(p -> p.getCategoriaIdCategoria() != idCategoria);
            } catch (NumberFormatException ignorado) { }
        }
        if (filtroEstado != null && !filtroEstado.isBlank()) {
            productos.removeIf(p -> !filtroEstado.equals(p.getEstado()));
        }
        List<Talla> tallas = tallaService.listarTallas();
        List<Colores> colores = coloresService.listarColores();
        model.addAttribute("productos", productos);
        model.addAttribute("categorias", categoriaService.listarCategorias());
        model.addAttribute("subcategorias", subCategoriaService.listarSubCategorias());
        model.addAttribute("tallas", tallas);
        model.addAttribute("colores", colores);
        model.addAttribute("filtroCategoria", filtroCategoria);
        model.addAttribute("filtroEstado", filtroEstado);
        if (idEditar != null) {
            Producto editando = productoService.consultarProductoCrudo(idEditar);
            model.addAttribute("editando", editando);
            if (editando != null) {
                List<ProductosHasColores> variantes = variantesService.listarPorProducto(idEditar);
                model.addAttribute("variantes", variantes);

                // admin_productos.jsp armaba aqui un JSON {color: {talla: cantidad}} para el JavaScript.
                Map<Integer, Map<Integer, Integer>> porColor = new LinkedHashMap<>();
                for (ProductosHasColores v : variantes) {
                    porColor.computeIfAbsent(v.getColoresIdColor(), k -> new LinkedHashMap<>()).put(v.getTallaIdTalla(), v.getCantidadDisponible());
                }
                model.addAttribute("variantesPorColor", porColor);

                // Nombres de color y talla para la tabla de variantes (antes se buscaban con for dentro del JSP).
                Map<Integer, String> nombresColor = new HashMap<>();
                for (Colores co : colores) nombresColor.put(co.getIdColor(), co.getNombreColor());
                Map<Integer, String> nombresTalla = new HashMap<>();
                for (Talla t : tallas) nombresTalla.put(t.getIdTalla(), t.getNombreTalla());
                model.addAttribute("nombresColor", nombresColor);
                model.addAttribute("nombresTalla", nombresTalla);
            }
        }
        return "admin_productos";
    }

    @PostMapping("/admin/productos")
    public String accion(@RequestParam(value = "imagen", required = false) MultipartFile imagen,
                         HttpServletRequest req, Model model) throws IOException {
        if (!admin(req)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        if (!seguridadAplicacion.csrfValido(req)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        String accion = req.getParameter("action");
        Integer volverEditar = null;
        try {
            switch (accion == null ? "" : accion) {
                case "crear": {
                    Producto p = leerFormulario(req, new Producto());
                    p.setImagenPrincipal(subirImagenSiViene(imagen, null));
                    boolean ok = productoService.insertarProducto(p);
                    model.addAttribute(ok ? "exito" : "error", ok ? "Producto creado." : "No fue posible crear el producto.");
                    break;
                }
                case "actualizar": {
                    int id = Integer.parseInt(req.getParameter("id"));
                    Producto existente = productoService.consultarProducto(id);
                    if (existente == null) throw new IllegalArgumentException("El producto no existe.");
                    Producto p = leerFormulario(req, new Producto(), existente.getCantidadStock());
                    p.setIdProducto(id);
                    p.setImagenPrincipal(subirImagenSiViene(imagen, existente.getImagenPrincipal()));
                    boolean ok = productoService.actualizarProducto(p);
                    model.addAttribute(ok ? "exito" : "error", ok ? "Producto actualizado." : "No fue posible actualizar el producto.");
                    break;
                }
                case "eliminar": {
                    int id = Integer.parseInt(req.getParameter("id"));
                    boolean ok = productoService.eliminarProducto(id);
                    model.addAttribute(ok ? "exito" : "error", ok ? "Producto eliminado."
                            : "No fue posible eliminar: probablemente tiene compras o variantes asociadas.");
                    break;
                }
                case "guardarVariantes": {
                    int productoId = Integer.parseInt(req.getParameter("productoId"));
                    int colorId = Integer.parseInt(req.getParameter("colorId"));
                    int conStock = 0;
                    Map<Integer, Integer> actuales = new HashMap<>();
                    for (ProductosHasColores va : variantesService.listarPorProducto(productoId)) {
                        if (va.getColoresIdColor() == colorId) actuales.put(va.getTallaIdTalla(), va.getCantidadDisponible());
                    }
                    for (Talla t : tallaService.listarTallas()) {
                        int actual = actuales.getOrDefault(t.getIdTalla(), 0);
                        String disp = req.getParameter("disp_" + t.getIdTalla());
                        int cantidad = disp == null || disp.isBlank() ? 0 : cantidadSegunDisponibilidad(disp, actual, 10);
                        if (cantidad > 0) {
                            ProductosHasColores v = new ProductosHasColores();
                            v.setProductoIdProducto(productoId);
                            v.setColoresIdColor(colorId);
                            v.setTallaIdTalla(t.getIdTalla());
                            v.setCantidadDisponible(cantidad);
                            variantesService.guardarVariante(v);
                            conStock++;
                        } else {
                            variantesService.eliminarVariante(productoId, colorId, t.getIdTalla());
                        }
                    }
                    model.addAttribute("exito", "Tallas guardadas para ese color (" + conStock + " disponibles).");
                    volverEditar = productoId;
                    break;
                }
                case "eliminarVariante": {
                    int productoId = Integer.parseInt(req.getParameter("productoId"));
                    int colorId = Integer.parseInt(req.getParameter("colorId"));
                    int tallaId = Integer.parseInt(req.getParameter("tallaId"));
                    boolean ok = variantesService.eliminarVariante(productoId, colorId, tallaId);
                    model.addAttribute(ok ? "exito" : "error", ok ? "Variante eliminada." : "No fue posible eliminar la variante.");
                    volverEditar = productoId;
                    break;
                }
                default:
                    model.addAttribute("error", "Acción no reconocida.");
            }
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage() != null ? ex.getMessage() : "Datos inválidos.");
        }
        return mostrarFormulario(req, model, volverEditar);
    }

    /**
     * El administrador no escribe cantidades: elige Disponible / Pocas unidades / No disponible.
     * En la base se sigue guardando un numero; si el estado no cambia, se conserva el numero actual.
     */
    static int cantidadSegunDisponibilidad(String disponibilidad, int actual, int porDefectoDisponible) {
        if (disponibilidad == null) throw new IllegalArgumentException("Selecciona la disponibilidad.");
        switch (disponibilidad) {
            case "disponible":
                return actual > LIMITE_POCAS_UNIDADES ? actual : porDefectoDisponible;
            case "pocas":
                return actual >= 1 && actual <= LIMITE_POCAS_UNIDADES ? actual : 3;
            case "agotado":
                return 0;
            default:
                throw new IllegalArgumentException("Disponibilidad no válida.");
        }
    }

    private Producto leerFormulario(HttpServletRequest req, Producto p) {
        return leerFormulario(req, p, 0);
    }

    private Producto leerFormulario(HttpServletRequest req, Producto p, int stockActual) {
        String nombre = limpiar(req.getParameter("nombre"));
        if (nombre.length() < 3) throw new IllegalArgumentException("El nombre debe tener al menos 3 caracteres.");
        p.setNombreProducto(nombre);
        p.setDescripcion(limpiar(req.getParameter("descripcion")));
        p.setPrecioProducto(parseFloat(req.getParameter("precioProducto"), "El precio es obligatorio y debe ser mayor a 0."));
        if (p.getPrecioProducto() <= 0) throw new IllegalArgumentException("El precio debe ser mayor a 0.");
        String precioOferta = req.getParameter("precioOferta");
        if (precioOferta != null && !precioOferta.isBlank()) {
            double oferta = parseFloat(precioOferta, "El precio de oferta no es válido.");
            if (oferta <= 0 || oferta >= p.getPrecioProducto())
                throw new IllegalArgumentException("El precio de oferta debe ser mayor a 0 y menor al precio normal.");
            p.setPrecioOferta(oferta);
        } else {
            p.setPrecioOferta(null);
        }
        p.setCantidadStock(cantidadSegunDisponibilidad(req.getParameter("disponibilidad"), stockActual, 20));
        p.setCategoriaIdCategoria(parseInt(req.getParameter("categoriaId"), "Selecciona una categoría."));
        String subcategoria = req.getParameter("subcategoriaId");
        p.setSubCategoriaIdSubcategoria(subcategoria == null || subcategoria.isBlank() ? null : parseInt(subcategoria, "Subcategoría inválida."));
        String estado = req.getParameter("estado");
        p.setEstado("Inactivo".equals(estado) ? "Inactivo" : "Activo");
        p.setFechaInicioOferta(parseFechaHora(req.getParameter("fechaInicioOferta")));
        p.setFechaFinOferta(parseFechaHora(req.getParameter("fechaFinOferta")));
        return p;
    }

    /**
     * Guarda la imagen subida y devuelve la ruta que va en la base de datos ("assets/productos/xxx.jpg").
     * En NetBeans se guardaba en la carpeta desplegada; aqui en uploads/assets/productos (ver WebConfig).
     */
    private String subirImagenSiViene(MultipartFile parte, String imagenActual) throws IOException {
        if (parte == null || parte.isEmpty()) return imagenActual;
        String nombreOriginal = parte.getOriginalFilename();
        String extension = "";
        if (nombreOriginal != null && nombreOriginal.contains(".")) {
            extension = nombreOriginal.substring(nombreOriginal.lastIndexOf('.')).toLowerCase();
        }
        if (!extension.matches("\\.(jpg|jpeg|png|webp|gif)")) {
            throw new IllegalArgumentException("Formato de imagen no permitido (usa jpg, png, webp o gif).");
        }
        String nombreArchivo = UUID.randomUUID() + extension;
        Path carpeta = Paths.get(carpetaSubidas, "assets", "productos");
        if (!Files.exists(carpeta)) Files.createDirectories(carpeta);
        try (InputStream entrada = parte.getInputStream()) {
            Files.copy(entrada, carpeta.resolve(nombreArchivo));
        }
        return "assets/productos/" + nombreArchivo;
    }

    private Timestamp parseFechaHora(String valor) {
        if (valor == null || valor.isBlank()) return null;
        try {
            return Timestamp.valueOf(LocalDateTime.parse(valor));
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Formato de fecha/hora de oferta inválido.");
        }
    }

    private float parseFloat(String v, String mensajeError) {
        try {
            return Float.parseFloat(v);
        } catch (NumberFormatException | NullPointerException ex) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private int parseInt(String v, String mensajeError) {
        try {
            return Integer.parseInt(v);
        } catch (NumberFormatException | NullPointerException ex) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private String limpiar(String v) {
        return v == null ? "" : v.trim();
    }
}
