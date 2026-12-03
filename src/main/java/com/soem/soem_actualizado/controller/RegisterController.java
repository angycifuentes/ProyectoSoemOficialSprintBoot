package com.soem.soem_actualizado.controller;

import com.soem.soem_actualizado.entity.Usuario;
import com.soem.soem_actualizado.seguridad.GoogleServicio;
import com.soem.soem_actualizado.seguridad.SeguridadAplicacion;
import com.soem.soem_actualizado.service.TipoDocumentoService;
import com.soem.soem_actualizado.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

/** Registro de clientes. Reemplaza a Servlets.RegisterServlet (@WebServlet("/register")). */
@Controller
public class RegisterController {

    private final UsuarioService usuarioService;
    private final TipoDocumentoService tipoDocumentoService;
    private final SeguridadAplicacion seguridadAplicacion;
    private final GoogleServicio googleServicio;

    public RegisterController(UsuarioService usuarioService,
                              TipoDocumentoService tipoDocumentoService,
                              SeguridadAplicacion seguridadAplicacion,
                              GoogleServicio googleServicio) {
        this.usuarioService = usuarioService;
        this.tipoDocumentoService = tipoDocumentoService;
        this.seguridadAplicacion = seguridadAplicacion;
        this.googleServicio = googleServicio;
    }

    @GetMapping("/register")
    public String mostrarRegistro(HttpServletRequest req, Model model) {
        seguridadAplicacion.csrf(req.getSession());
        return mostrar(req, model);
    }

    @PostMapping("/register")
    public String registrar(HttpServletRequest req, Model model) {
        if (!seguridadAplicacion.csrfValido(req)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solicitud no válida");
        }
        String n = limpiar(req.getParameter("nombre")), a = limpiar(req.getParameter("apellido")),
                d = limpiar(req.getParameter("numeroDocumento")), t = limpiar(req.getParameter("telefono")),
                c = limpiar(req.getParameter("correo")).toLowerCase(), p = req.getParameter("contrasena"),
                pc = req.getParameter("confirmarContrasena");
        int tipoDoc = tipoDocumentoService.tipoDocumento(req.getParameter("tipoDocumento"));
        String error = null;
        if (tipoDoc == 0) error = "Selecciona tu tipo de documento.";
        else if (d.isBlank()) error = "El número de documento es obligatorio.";
        else if (!d.matches("\\d{5,15}")) error = "El número de documento solo puede tener números (entre 5 y 15 dígitos).";
        else if (!t.isEmpty() && !t.matches("\\d{7,15}")) error = "El teléfono solo puede tener números (entre 7 y 15 dígitos).";
        else if (n.isBlank() || a.isBlank() || !c.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$") || p == null || p.length() < 10 || !p.equals(pc))
            error = "Revisa los datos: usa un correo válido y una contraseña de al menos 10 caracteres.";
        if (error != null) {
            model.addAttribute("error", error);
            return mostrar(req, model);
        }
        if (usuarioService.consultarUsuarioPorCorreo(c) != null) {
            model.addAttribute("error", "El correo ya está registrado.");
            return mostrar(req, model);
        }
        Usuario u = new Usuario();
        u.setNombreUsuario(n);
        u.setApellidoUsuario(a);
        u.setNumeroDocumento(d);
        u.setTelefono(t);
        u.setCorreo(c);
        u.setContrasena(seguridadAplicacion.hashPassword(p));
        u.setDireccion(limpiar(req.getParameter("direccion")));
        u.setAutorizacionDatos("Si");
        u.setRolesIdRol(2);
        u.setTipoDocumentoIdTipoDocumento(tipoDoc);
        if (usuarioService.insertarUsuario(u)) {
            model.addAttribute("exito", "Registro completado. Ya puedes iniciar sesión.");
        } else {
            model.addAttribute("error", "No fue posible registrar tu cuenta. Verifica documento y correo.");
        }
        return mostrar(req, model);
    }

    /** Muestra el formulario con la lista de tipos de documento (ordenada por ID). */
    private String mostrar(HttpServletRequest req, Model model) {
        model.addAttribute("tiposDocumento", tipoDocumentoService.listarTiposDocumento());
        model.addAttribute("googleActivo", googleServicio.activo());
        // register.jsp leia request.getParameter("tipoDocumento") para dejar marcado el tipo elegido
        model.addAttribute("tipoElegido", req.getParameter("tipoDocumento"));
        return "register";
    }

    private String limpiar(String v) {
        return v == null ? "" : v.trim();
    }
}
