package com.soem.soem_actualizado.controller;

import com.soem.soem_actualizado.entity.ConfiguracionSitio;
import com.soem.soem_actualizado.seguridad.SeguridadAplicacion;
import com.soem.soem_actualizado.service.ConfiguracionService;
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

/** Identidad de marca (nombre, colores, logo...). Reemplaza a Servlets.AdminIdentidadServlet (@WebServlet("/admin/identidad")). */
@Controller
public class AdminIdentidadController {

    /** @MultipartConfig(maxFileSize = 2 * 1024 * 1024) del Servlet original. */
    private static final long TAMANO_MAXIMO_IMAGEN = 2L * 1024 * 1024;

    private final ConfiguracionService configuracionService;
    private final SeguridadAplicacion seguridadAplicacion;
    private final String carpetaSubidas;

    public AdminIdentidadController(ConfiguracionService configuracionService,
                                    SeguridadAplicacion seguridadAplicacion,
                                    @Value("${soem.carpeta-subidas}") String carpetaSubidas) {
        this.configuracionService = configuracionService;
        this.seguridadAplicacion = seguridadAplicacion;
        this.carpetaSubidas = carpetaSubidas;
    }

    private boolean admin(HttpServletRequest r) {
        return seguridadAplicacion.tienePermiso(r, "Gestionar configuración");
    }

    @GetMapping("/admin/identidad")
    public String ver(HttpServletRequest req, Model model) {
        if (!admin(req)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        model.addAttribute("configuracion", configuracionService.obtener());
        return "admin_identidad";
    }

    @PostMapping("/admin/identidad")
    public String guardar(@RequestParam(value = "logo", required = false) MultipartFile logo,
                          @RequestParam(value = "favicon", required = false) MultipartFile favicon,
                          HttpServletRequest req, Model model) throws IOException {
        if (!admin(req)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        if (!seguridadAplicacion.csrfValido(req)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        try {
            ConfiguracionSitio actual = configuracionService.obtener();
            ConfiguracionSitio c = new ConfiguracionSitio();
            String nombre = limpiar(req.getParameter("nombreTienda"));
            if (nombre.isBlank()) throw new IllegalArgumentException("El nombre de la tienda es obligatorio.");
            c.setNombreTienda(nombre);
            c.setColorPrimario(validarHex(req.getParameter("colorPrimario"), "primario"));
            c.setColorSecundario(validarHex(req.getParameter("colorSecundario"), "secundario"));
            c.setColorAcento(validarHex(req.getParameter("colorAcento"), "de acento"));
            c.setContactoWhatsapp(limpiar(req.getParameter("contactoWhatsapp")));
            String email = limpiar(req.getParameter("contactoEmail"));
            c.setContactoEmail(email.isBlank() ? null : email);
            String descripcion = limpiar(req.getParameter("descripcionTienda"));
            c.setDescripcionTienda(descripcion.isBlank() ? null : descripcion);
            c.setLogoUrl(subirImagenSiViene(logo, "logo", actual.getLogoUrl()));
            c.setFaviconUrl(subirImagenSiViene(favicon, "favicon", actual.getFaviconUrl()));
            boolean ok = configuracionService.actualizar(c);
            model.addAttribute(ok ? "exito" : "error", ok ? "Identidad actualizada." : "No fue posible actualizar la identidad.");
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
        }
        return ver(req, model);
    }

    private String validarHex(String valor, String etiqueta) {
        if (valor == null || !valor.matches("^#[0-9A-Fa-f]{6}$")) {
            throw new IllegalArgumentException("El color " + etiqueta + " debe ser un hexadecimal válido, ej: #C9A24D.");
        }
        return valor.toUpperCase();
    }

    private String subirImagenSiViene(MultipartFile parte, String campo, String actual) throws IOException {
        if (parte == null || parte.isEmpty()) return actual;
        if (parte.getSize() > TAMANO_MAXIMO_IMAGEN) {
            // En NetBeans el servidor rechazaba el archivo (error 500); aqui pasa lo mismo.
            throw new IllegalStateException("La imagen de " + campo + " supera 2 MB.");
        }
        String nombreOriginal = parte.getOriginalFilename();
        String extension = "";
        if (nombreOriginal != null && nombreOriginal.contains(".")) {
            extension = nombreOriginal.substring(nombreOriginal.lastIndexOf('.')).toLowerCase();
        }
        if (!extension.matches("\\.(jpg|jpeg|png|webp|svg|ico)")) {
            throw new IllegalArgumentException("Formato de imagen no permitido para " + campo + ".");
        }
        String nombreArchivo = campo + "-" + UUID.randomUUID() + extension;
        Path carpeta = Paths.get(carpetaSubidas, "assets", "identidad");
        if (!Files.exists(carpeta)) Files.createDirectories(carpeta);
        try (InputStream entrada = parte.getInputStream()) {
            Files.copy(entrada, carpeta.resolve(nombreArchivo));
        }
        return "assets/identidad/" + nombreArchivo;
    }

    private String limpiar(String v) {
        return v == null ? "" : v.trim();
    }
}
