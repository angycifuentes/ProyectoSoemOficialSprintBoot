package com.soem.soem_actualizado.seguridad;

import com.soem.soem_actualizado.entity.Usuario;
import com.soem.soem_actualizado.service.PermisosService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * Inicia la sesion de un usuario (lo usan el login normal y el login con Google)
 * y dice a que pagina mandarlo segun sus permisos. Misma logica que Seguridad.InicioSesion.
 */
@Component
public class InicioSesion {

    private final SeguridadAplicacion seguridadAplicacion;
    private final PermisosService permisosService;

    public InicioSesion(SeguridadAplicacion seguridadAplicacion, PermisosService permisosService) {
        this.seguridadAplicacion = seguridadAplicacion;
        this.permisosService = permisosService;
    }

    /** Devuelve la ruta de destino, por ejemplo "/home" o "/admin/productos". */
    public String iniciar(HttpServletRequest req, Usuario u) {
        // Regenerar la sesión al iniciar sesión, como protección contra fijación de sesión.
        HttpSession antigua = req.getSession(false);
        if (antigua != null) antigua.invalidate();
        HttpSession s = req.getSession(true);
        s.setAttribute("usuarioId", u.getIdUsuario());
        s.setAttribute("usuarioNombre", u.getNombreUsuario());
        s.setAttribute("usuarioRol", u.getRolesIdRol());
        seguridadAplicacion.csrf(s);
        // Un solo botón de "Iniciar sesión": el destino se detecta solo según los
        // permisos reales del rol (el control de acceso de cada panel admin sigue
        // siendo SeguridadAplicacion.tienePermiso en cada controlador).
        Set<String> permisos = permisosService.permisosDeRol(u.getRolesIdRol());
        if (permisos.contains("Gestionar productos")) return "/admin/productos";
        if (permisos.contains("Gestionar categorías")) return "/admin/categorias";
        if (permisos.contains("Gestionar configuración")) return "/admin/identidad";
        if (permisos.contains("Gestionar usuarios")) return "/admin/usuarios";
        return "/home";
    }
}
