package com.soem.soem_actualizado.controller;

import com.soem.soem_actualizado.entity.Usuario;
import com.soem.soem_actualizado.seguridad.GoogleServicio;
import com.soem.soem_actualizado.seguridad.GoogleServicio.PerfilGoogle;
import com.soem.soem_actualizado.seguridad.InicioSesion;
import com.soem.soem_actualizado.seguridad.SeguridadAplicacion;
import com.soem.soem_actualizado.service.TipoDocumentoService;
import com.soem.soem_actualizado.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

/**
 * La persona entro con Google por primera vez: completa su documento y se crea la cuenta.
 * Reemplaza a Servlets.RegistroGoogleServlet (@WebServlet("/registro-google")).
 */
@Controller
public class RegistroGoogleController {

    private final TipoDocumentoService tipoDocumentoService;
    private final UsuarioService usuarioService;
    private final SeguridadAplicacion seguridadAplicacion;
    private final InicioSesion inicioSesion;

    public RegistroGoogleController(TipoDocumentoService tipoDocumentoService,
                                    UsuarioService usuarioService,
                                    SeguridadAplicacion seguridadAplicacion,
                                    InicioSesion inicioSesion) {
        this.tipoDocumentoService = tipoDocumentoService;
        this.usuarioService = usuarioService;
        this.seguridadAplicacion = seguridadAplicacion;
        this.inicioSesion = inicioSesion;
    }

    @GetMapping("/registro-google")
    public String mostrarFormulario(HttpServletRequest req, Model model) {
        PerfilGoogle perfil = perfilPendiente(req);
        if (perfil == null) {
            return "redirect:/login";
        }
        seguridadAplicacion.csrf(req.getSession());
        return mostrar(req, model, perfil, perfil.getNombre(), perfil.getApellido());
    }

    @PostMapping("/registro-google")
    public String registrar(HttpServletRequest req, Model model) {
        if (!seguridadAplicacion.csrfValido(req)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solicitud no válida");
        }
        PerfilGoogle perfil = perfilPendiente(req);
        if (perfil == null) {
            return "redirect:/login";
        }
        String nombre = limpiar(req.getParameter("nombre")), apellido = limpiar(req.getParameter("apellido"));
        String documento = limpiar(req.getParameter("numeroDocumento")), telefono = limpiar(req.getParameter("telefono"));
        int tipoDoc = tipoDocumentoService.tipoDocumento(req.getParameter("tipoDocumento"));
        String error = null;
        if (nombre.length() < 2 || apellido.length() < 2) error = "Escribe tu nombre y tu apellido.";
        else if (tipoDoc == 0) error = "Selecciona tu tipo de documento.";
        else if (documento.isEmpty()) error = "El número de documento es obligatorio.";
        else if (!documento.matches("\\d{5,15}")) error = "El número de documento solo puede tener números (entre 5 y 15 dígitos).";
        else if (!telefono.isEmpty() && !telefono.matches("\\d{7,15}")) error = "El teléfono solo puede tener números (entre 7 y 15 dígitos).";
        if (error != null) {
            model.addAttribute("error", error);
            return mostrar(req, model, perfil, nombre, apellido);
        }
        Usuario u = usuarioService.consultarUsuarioPorCorreo(perfil.getCorreo());
        if (u == null) {
            Usuario nuevo = new Usuario();
            nuevo.setNombreUsuario(nombre);
            nuevo.setApellidoUsuario(apellido);
            nuevo.setNumeroDocumento(documento);
            nuevo.setTelefono(telefono);
            nuevo.setCorreo(perfil.getCorreo());
            // Entra con Google, asi que se le pone una contraseña aleatoria que nadie conoce.
            // Si algun dia quiere entrar con correo y contraseña, usa "¿Olvidaste tu contraseña?".
            nuevo.setContrasena(seguridadAplicacion.hashPassword(GoogleServicio.aleatorio(32)));
            nuevo.setAutorizacionDatos("Si");
            nuevo.setRolesIdRol(2);
            nuevo.setTipoDocumentoIdTipoDocumento(tipoDoc);
            if (!usuarioService.insertarUsuario(nuevo)) {
                model.addAttribute("error", "No fue posible crear tu cuenta. Puede que ese número de documento ya esté registrado.");
                return mostrar(req, model, perfil, nombre, apellido);
            }
            u = usuarioService.consultarUsuarioPorCorreo(perfil.getCorreo());
            if (u == null) {
                model.addAttribute("error", "No fue posible crear tu cuenta. Intenta de nuevo.");
                return mostrar(req, model, perfil, nombre, apellido);
            }
        }
        return "redirect:" + inicioSesion.iniciar(req, u);
    }

    private String mostrar(HttpServletRequest req, Model model, PerfilGoogle perfil, String nombre, String apellido) {
        model.addAttribute("tiposDocumento", tipoDocumentoService.listarTiposDocumento());
        model.addAttribute("correoGoogle", perfil.getCorreo());
        model.addAttribute("nombre", nombre);
        model.addAttribute("apellido", apellido);
        // registro_google.jsp volvia a llenar estos campos con request.getParameter(...)
        model.addAttribute("tipoElegido", req.getParameter("tipoDocumento"));
        model.addAttribute("numeroDocumentoIngresado", req.getParameter("numeroDocumento"));
        model.addAttribute("telefonoIngresado", req.getParameter("telefono"));
        return "registro_google";
    }

    private PerfilGoogle perfilPendiente(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s == null ? null : (PerfilGoogle) s.getAttribute(GoogleLoginController.SESION_PERFIL);
    }

    private String limpiar(String v) {
        return v == null ? "" : v.trim();
    }
}
