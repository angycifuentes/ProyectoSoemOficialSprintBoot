package com.soem.soem_actualizado.controller;

import com.soem.soem_actualizado.entity.Usuario;
import com.soem.soem_actualizado.seguridad.SeguridadAplicacion;
import com.soem.soem_actualizado.service.RolesService;
import com.soem.soem_actualizado.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

/** Panel de usuarios. Reemplaza a Servlets.AdminUsuariosServlet (@WebServlet("/admin/usuarios")). */
@Controller
public class AdminUsuariosController {

    private final UsuarioService usuarioService;
    private final RolesService rolesService;
    private final SeguridadAplicacion seguridadAplicacion;

    public AdminUsuariosController(UsuarioService usuarioService,
                                   RolesService rolesService,
                                   SeguridadAplicacion seguridadAplicacion) {
        this.usuarioService = usuarioService;
        this.rolesService = rolesService;
        this.seguridadAplicacion = seguridadAplicacion;
    }

    private boolean admin(HttpServletRequest r) {
        return seguridadAplicacion.tienePermiso(r, "Gestionar usuarios");
    }

    @GetMapping("/admin/usuarios")
    public String ver(HttpServletRequest req, Model model) {
        if (!admin(req)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        List<Usuario> usuarios = usuarioService.listarUsuarios();
        model.addAttribute("usuarios", usuarios);
        model.addAttribute("roles", rolesService.listarRoles());
        String verId = req.getParameter("ver");
        if (verId != null) {
            try {
                int id = Integer.parseInt(verId);
                usuarios.stream().filter(u -> u.getIdUsuario() == id).findFirst().ifPresent(u -> model.addAttribute("verUsuario", u));
            } catch (NumberFormatException ignorado) { }
        }
        return "admin_usuarios";
    }

    @PostMapping("/admin/usuarios")
    public String accion(HttpServletRequest req, Model model) {
        if (!admin(req)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        if (!seguridadAplicacion.csrfValido(req)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        String accion = req.getParameter("action");
        try {
            if ("crearEmpleado".equals(accion)) {
                String nombre = limpiar(req.getParameter("nombre"));
                String apellido = limpiar(req.getParameter("apellido"));
                String documento = limpiar(req.getParameter("numeroDocumento"));
                String telefono = limpiar(req.getParameter("telefono"));
                String correo = limpiar(req.getParameter("correo")).toLowerCase();
                String contrasena = req.getParameter("contrasena");
                String confirmar = req.getParameter("confirmarContrasena");
                int rolId = parseInt(req.getParameter("rolId"), "Selecciona un rol.");
                if (rolId != 1) {
                    throw new IllegalArgumentException("Desde aquí solo se crean cuentas de Admin. Los clientes se registran desde la tienda.");
                }
                if (documento.isBlank()) {
                    throw new IllegalArgumentException("El número de documento es obligatorio.");
                }
                if (!documento.matches("\\d{5,15}")) {
                    throw new IllegalArgumentException("El número de documento solo puede tener números (entre 5 y 15 dígitos).");
                }
                if (!telefono.isEmpty() && !telefono.matches("\\d{7,15}")) {
                    throw new IllegalArgumentException("El teléfono solo puede tener números (entre 7 y 15 dígitos).");
                }
                if (nombre.isBlank() || apellido.isBlank() || documento.isBlank()
                        || !correo.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
                        || contrasena == null || contrasena.length() < 10 || !contrasena.equals(confirmar)) {
                    throw new IllegalArgumentException("Revisa los datos: correo válido, documento y una contraseña de al menos 10 caracteres iguales en ambos campos.");
                }
                if (usuarioService.consultarUsuarioPorCorreo(correo) != null) {
                    throw new IllegalArgumentException("Ya existe una cuenta con ese correo.");
                }
                Usuario u = new Usuario();
                u.setNombreUsuario(nombre);
                u.setApellidoUsuario(apellido);
                u.setNumeroDocumento(documento);
                u.setTelefono(telefono);
                u.setCorreo(correo);
                u.setContrasena(seguridadAplicacion.hashPassword(contrasena));
                u.setDireccion(limpiar(req.getParameter("direccion")));
                u.setAutorizacionDatos("Si");
                u.setRolesIdRol(rolId);
                u.setTipoDocumentoIdTipoDocumento(1);
                boolean ok = usuarioService.insertarUsuario(u);
                model.addAttribute(ok ? "exito" : "error", ok ? "Cuenta de personal creada." : "No fue posible crear la cuenta. Verifica documento y correo.");
            } else if ("cambiarRol".equals(accion)) {
                int id = parseInt(req.getParameter("id"), "Usuario inválido.");
                int rolId = parseInt(req.getParameter("rolId"), "Selecciona un rol.");
                if (rolId != 1 && rolId != 2) {
                    throw new IllegalArgumentException("Rol no válido: solo existen Admin y Cliente.");
                }
                boolean ok = usuarioService.cambiarRol(id, rolId);
                model.addAttribute(ok ? "exito" : "error", ok ? "Rol actualizado." : "No fue posible actualizar el rol.");
            } else {
                model.addAttribute("error", "Acción no reconocida.");
            }
        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
        }
        return ver(req, model);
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
