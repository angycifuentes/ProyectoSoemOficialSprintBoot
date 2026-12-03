package com.soem.soem_actualizado.config;

import com.soem.soem_actualizado.entity.ConfiguracionSitio;
import com.soem.soem_actualizado.seguridad.SeguridadAplicacion;
import com.soem.soem_actualizado.seguridad.Util;
import com.soem.soem_actualizado.service.CategoriaService;
import com.soem.soem_actualizado.service.ConfiguracionService;
import com.soem.soem_actualizado.service.PermisosService;
import com.soem.soem_actualizado.service.TiendaService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Year;
import java.util.Collections;
import java.util.Set;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

/**
 * Datos comunes de TODAS las paginas: lo que antes calculaban header.jsp y footer.jsp
 * con codigo Java dentro de la vista.
 *
 * postHandle se ejecuta DESPUES del controlador y ANTES de dibujar la pagina, igual que
 * el header.jsp se ejecutaba despues del Servlet. Asi, por ejemplo, si el perfil cambia
 * el nombre del usuario, el menu ya muestra el nombre nuevo.
 */
@Component
public class DatosVistaInterceptor implements HandlerInterceptor {

    private final ConfiguracionService configuracionService;
    private final CategoriaService categoriaService;
    private final PermisosService permisosService;
    private final TiendaService tiendaService;
    private final SeguridadAplicacion seguridadAplicacion;

    public DatosVistaInterceptor(ConfiguracionService configuracionService,
                                 CategoriaService categoriaService,
                                 PermisosService permisosService,
                                 TiendaService tiendaService,
                                 SeguridadAplicacion seguridadAplicacion) {
        this.configuracionService = configuracionService;
        this.categoriaService = categoriaService;
        this.permisosService = permisosService;
        this.tiendaService = tiendaService;
        this.seguridadAplicacion = seguridadAplicacion;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
                           ModelAndView modelAndView) {
        // Si no hay pagina que dibujar (redirect, forward, archivo) no hace falta nada.
        if (modelAndView == null || modelAndView.getViewName() == null
                || modelAndView.getViewName().startsWith("redirect:")
                || modelAndView.getViewName().startsWith("forward:")) {
            return;
        }

        /* ===================== header.jsp ===================== */
        HttpSession sesion = request.getSession(false);
        Integer usuarioId = sesion == null ? null : (Integer) sesion.getAttribute("usuarioId");
        Integer usuarioRol = sesion == null ? null : (Integer) sesion.getAttribute("usuarioRol");
        String usuarioNombre = sesion == null ? null : (String) sesion.getAttribute("usuarioNombre");
        int deseos = usuarioId == null ? 0 : tiendaService.contarDeseos(usuarioId);
        String csrf = seguridadAplicacion.csrf(request.getSession());
        ConfiguracionSitio identidad = configuracionService.obtener();
        String nombreTienda = identidad.getNombreTienda() != null ? identidad.getNombreTienda().toUpperCase() : "SOEM OFICIAL";
        int espacio = nombreTienda.indexOf(' ');
        String marcaPrincipal = espacio < 0 ? nombreTienda : nombreTienda.substring(0, espacio);
        String marcaResto = espacio < 0 ? "" : nombreTienda.substring(espacio + 1);
        Set<String> misPermisos = usuarioRol == null ? Collections.emptySet() : permisosService.permisosDeRol(usuarioRol);
        boolean puedeCategorias = misPermisos.contains("Gestionar categorías");
        boolean puedeProductos = misPermisos.contains("Gestionar productos");
        boolean puedeIdentidad = misPermisos.contains("Gestionar configuración");
        boolean puedeUsuarios = misPermisos.contains("Gestionar usuarios");
        boolean esPersonalAdmin = puedeCategorias || puedeProductos || puedeIdentidad || puedeUsuarios;

        modelAndView.addObject("usuarioId", usuarioId);
        modelAndView.addObject("usuarioNombre", usuarioNombre);
        modelAndView.addObject("deseos", deseos);
        modelAndView.addObject("csrf", csrf);
        modelAndView.addObject("identidad", identidad);
        modelAndView.addObject("marcaPrincipal", marcaPrincipal);
        modelAndView.addObject("marcaResto", marcaResto);
        modelAndView.addObject("puedeCategorias", puedeCategorias);
        modelAndView.addObject("puedeProductos", puedeProductos);
        modelAndView.addObject("puedeIdentidad", puedeIdentidad);
        modelAndView.addObject("puedeUsuarios", puedeUsuarios);
        modelAndView.addObject("esPersonalAdmin", esPersonalAdmin);
        modelAndView.addObject("categoriasNav", categoriaService.listarCategorias());
        modelAndView.addObject("busquedaActual", Util.parametroUtf8(request, "q"));

        /* ===================== footer.jsp ===================== */
        // Boton flotante de WhatsApp: numero solo con digitos y con el indicativo de Colombia (57).
        // No se muestra en las paginas del panel de administracion.
        String numeroWhatsappFlotante = identidad.getContactoWhatsapp() == null ? "" : identidad.getContactoWhatsapp().replaceAll("[^0-9]", "");
        if (!numeroWhatsappFlotante.isEmpty() && !numeroWhatsappFlotante.startsWith("57")) {
            numeroWhatsappFlotante = "57" + numeroWhatsappFlotante;
        }
        String rutaPagina = request.getRequestURI();
        boolean esPaginaAdmin = rutaPagina.startsWith(request.getContextPath() + "/admin");
        String nombreTiendaWhatsapp = identidad.getNombreTienda() != null ? identidad.getNombreTienda() : "SOEM Oficial";
        String mensajeWhatsapp = URLEncoder.encode("Hola, vengo de la página de " + nombreTiendaWhatsapp + " y quiero más información.",
                StandardCharsets.UTF_8).replace("+", "%20");

        modelAndView.addObject("mostrarWhatsappFlotante", !numeroWhatsappFlotante.isEmpty() && !esPaginaAdmin);
        modelAndView.addObject("urlWhatsappFlotante", "https://wa.me/" + numeroWhatsappFlotante + "?text=" + mensajeWhatsapp);
        modelAndView.addObject("anioActual", Year.now().toString());
    }
}
