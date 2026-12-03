package com.soem.soem_actualizado.seguridad;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import jakarta.json.JsonString;
import jakarta.json.JsonValue;
import java.io.IOException;
import java.io.Serializable;
import java.io.StringReader;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/**
 * "Continuar con Google" (OAuth 2.0 / OpenID Connect). Misma logica que Seguridad.GoogleServicio.
 *
 * Pasos:
 *  1) La pagina manda a la persona a Google (urlAutorizacion).
 *  2) Google la devuelve a /login/google/callback con un "code".
 *  3) Con ese code, el servidor le pide a Google los datos de la persona
 *     (correo, nombre) directamente y por HTTPS (obtenerPerfil).
 *
 * El "ID de cliente" y el "secreto" se crean gratis en Google Cloud y se ponen en
 * src/main/resources/configuracion-privada.properties. Si estan vacios, el boton de Google no aparece.
 * Para leer las respuestas de Google (JSON) se usa Jakarta JSON (dependencias jakarta.json-api y parsson del pom.xml).
 */
@Service
public class GoogleServicio {

    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private final ConfiguracionPrivada configuracionPrivada;

    public GoogleServicio(ConfiguracionPrivada configuracionPrivada) {
        this.configuracionPrivada = configuracionPrivada;
    }

    /** Datos que devuelve Google de la persona. */
    public static final class PerfilGoogle implements Serializable {
        private static final long serialVersionUID = 1L;
        private final String correo;
        private final boolean correoVerificado;
        private final String nombre;
        private final String apellido;

        public PerfilGoogle(String correo, boolean correoVerificado, String nombre, String apellido) {
            this.correo = correo;
            this.correoVerificado = correoVerificado;
            this.nombre = nombre;
            this.apellido = apellido;
        }
        public String getCorreo() { return correo; }
        public boolean isCorreoVerificado() { return correoVerificado; }
        public String getNombre() { return nombre; }
        public String getApellido() { return apellido; }
    }

    public boolean activo() {
        return !configuracionPrivada.googleClientId().isEmpty() && !configuracionPrivada.googleClientSecret().isEmpty();
    }

    public String urlAutorizacion(String redirectUri, String state) {
        Map<String, String> p = new LinkedHashMap<>();
        p.put("client_id", configuracionPrivada.googleClientId());
        p.put("redirect_uri", redirectUri);
        p.put("response_type", "code");
        p.put("scope", "openid email profile");
        p.put("state", state);
        p.put("prompt", "select_account");
        return "https://accounts.google.com/o/oauth2/v2/auth?" + formulario(p);
    }

    /** Cambia el "code" por los datos de la persona. Devuelve null si algo falla. */
    public PerfilGoogle obtenerPerfil(String code, String redirectUri) {
        try {
            Map<String, String> form = new LinkedHashMap<>();
            form.put("code", code);
            form.put("client_id", configuracionPrivada.googleClientId());
            form.put("client_secret", configuracionPrivada.googleClientSecret());
            form.put("redirect_uri", redirectUri);
            form.put("grant_type", "authorization_code");
            HttpRequest pedirToken = HttpRequest.newBuilder(URI.create("https://oauth2.googleapis.com/token"))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(formulario(form)))
                    .build();
            HttpResponse<String> r1 = HTTP.send(pedirToken, HttpResponse.BodyHandlers.ofString());
            if (r1.statusCode() != 200) {
                System.err.println("Google no entrego el token (HTTP " + r1.statusCode() + ")");
                return null;
            }
            String accessToken = texto(leer(r1.body()), "access_token");
            if (accessToken.isEmpty()) {
                return null;
            }
            HttpRequest pedirDatos = HttpRequest.newBuilder(URI.create("https://openidconnect.googleapis.com/v1/userinfo"))
                    .timeout(Duration.ofSeconds(10))
                    .header("Authorization", "Bearer " + accessToken)
                    .GET()
                    .build();
            HttpResponse<String> r2 = HTTP.send(pedirDatos, HttpResponse.BodyHandlers.ofString());
            if (r2.statusCode() != 200) {
                return null;
            }
            JsonObject info = leer(r2.body());
            String correo = texto(info, "email");
            if (correo.isEmpty()) {
                return null;
            }
            JsonValue v = info.get("email_verified");
            boolean verificado = v != null && (v == JsonValue.TRUE
                    || (v instanceof JsonString && "true".equals(((JsonString) v).getString())));
            return new PerfilGoogle(correo.toLowerCase(), verificado, texto(info, "given_name"), texto(info, "family_name"));
        } catch (IOException | RuntimeException e) {
            System.err.println("Error al iniciar sesión con Google: " + e.getMessage());
            return null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }

    /**
     * Texto aleatorio seguro (para el "state" de Google y para la contraseña aleatoria
     * de quien se registra con Google). Antes era GoogleLoginServlet.aleatorio(bytes).
     */
    public static String aleatorio(int bytes) {
        byte[] b = new byte[bytes];
        ALEATORIO.nextBytes(b);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
    }

    private static JsonObject leer(String json) {
        try (JsonReader r = Json.createReader(new StringReader(json))) {
            return r.readObject();
        }
    }

    private static String texto(JsonObject o, String clave) {
        JsonValue v = o.get(clave);
        return v instanceof JsonString ? ((JsonString) v).getString().trim() : "";
    }

    private static String formulario(Map<String, String> datos) {
        return datos.entrySet().stream()
                .map(e -> URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8) + "=" + URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8))
                .collect(Collectors.joining("&"));
    }
}
