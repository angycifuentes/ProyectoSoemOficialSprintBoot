package com.soem.soem_actualizado.seguridad;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

/**
 * Calcula la direccion publica de la pagina (para los enlaces que van en los correos
 * y para la direccion de regreso de Google). Misma logica que Seguridad.UrlPublica.
 *
 * Por seguridad NO se confia en cualquier nombre de servidor que mande el navegador:
 * solo se aceptan localhost y los enlaces temporales *.trycloudflare.com.
 * Si la pagina se publica con un dominio propio, se pone en url-publica
 * (archivo src/main/resources/configuracion-privada.properties).
 */
@Component
public class UrlPublica {

    private final ConfiguracionPrivada configuracionPrivada;

    public UrlPublica(ConfiguracionPrivada configuracionPrivada) {
        this.configuracionPrivada = configuracionPrivada;
    }

    public String base(HttpServletRequest req) {
        String configurada = configuracionPrivada.urlPublica();
        if (!configurada.isEmpty()) {
            return configurada.endsWith("/") ? configurada.substring(0, configurada.length() - 1) : configurada;
        }
        String host = req.getServerName() == null ? "" : req.getServerName().toLowerCase();
        if (host.matches("[a-z0-9-]+\\.trycloudflare\\.com")) {
            return "https://" + host + req.getContextPath();
        }
        if (host.equals("127.0.0.1")) {
            return "http://127.0.0.1:" + req.getServerPort() + req.getContextPath();
        }
        return "http://localhost:" + req.getServerPort() + req.getContextPath();
    }
}
