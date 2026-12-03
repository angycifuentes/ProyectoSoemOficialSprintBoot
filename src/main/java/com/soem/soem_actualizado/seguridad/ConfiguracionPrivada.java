package com.soem.soem_actualizado.seguridad;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import org.springframework.stereotype.Component;

/**
 * Lee los datos privados (Gmail y Google) del archivo
 *     src/main/resources/configuracion-privada.properties
 * (en NetBeans estaba en web/WEB-INF/configuracion-privada.properties).
 * Ese archivo NO se comparte ni se sube a GitHub (esta en .gitignore).
 * En Spring Boot los archivos de src/main/resources (fuera de "static") nunca
 * se pueden abrir desde el navegador, igual que pasaba con WEB-INF.
 *
 * Tambien se pueden dar como variables de entorno:
 *     SOEM_CORREO_USUARIO, SOEM_CORREO_CLAVE, SOEM_GOOGLE_CLIENT_ID,
 *     SOEM_GOOGLE_CLIENT_SECRET, SOEM_URL_PUBLICA
 * Las variables de entorno tienen prioridad sobre el archivo.
 *
 * El archivo se lee una sola vez: despues de cambiarlo, reinicia la aplicacion.
 */
@Component
public class ConfiguracionPrivada {

    private static final String ARCHIVO = "/configuracion-privada.properties";
    private volatile Properties datos;

    public ConfiguracionPrivada() {
    }

    public String correoUsuario() { return valor("correo.usuario", "SOEM_CORREO_USUARIO"); }
    public String correoClave() { return valor("correo.clave", "SOEM_CORREO_CLAVE").replace(" ", ""); }
    public String googleClientId() { return valor("google.client-id", "SOEM_GOOGLE_CLIENT_ID"); }
    public String googleClientSecret() { return valor("google.client-secret", "SOEM_GOOGLE_CLIENT_SECRET"); }
    public String urlPublica() { return valor("url-publica", "SOEM_URL_PUBLICA"); }

    private String valor(String clave, String variableEntorno) {
        String entorno = System.getenv(variableEntorno);
        if (entorno != null && !entorno.isBlank()) {
            return entorno.trim();
        }
        String v = cargar().getProperty(clave, "");
        return v.trim();
    }

    private Properties cargar() {
        Properties p = datos;
        if (p != null) {
            return p;
        }
        p = new Properties();
        try (InputStream in = ConfiguracionPrivada.class.getResourceAsStream(ARCHIVO)) {
            if (in != null) {
                p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            System.err.println("No se pudo leer " + ARCHIVO + ": " + e.getMessage());
        }
        datos = p;
        return p;
    }
}
