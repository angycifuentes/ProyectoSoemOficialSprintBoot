package com.soem.soem_actualizado.seguridad;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/**
 * Limita los intentos fallidos para frenar a quien intente adivinar contraseñas
 * probando muchas seguidas (fuerza bruta). Tambien limita los enlaces de "Recuperar contraseña".
 *
 * - Por correo: 5 intentos fallidos en 15 minutos bloquean ese correo 15 minutos.
 * - Por IP:    20 intentos fallidos en 15 minutos bloquean esa IP 15 minutos.
 *
 * Los contadores se guardan en memoria: se reinician si se reinicia el servidor.
 * Un inicio de sesion correcto borra el contador de ese correo.
 *
 * Spring crea UNA sola instancia de esta clase (@Component), asi que los contadores
 * se comparten entre todas las peticiones, igual que los "static" del original.
 */
@Component
public class LimiteIntentos {

    static final int MAX_POR_CORREO = 5;
    static final int MAX_POR_IP = 20;
    static final Duration VENTANA = Duration.ofMinutes(15);
    static final Duration BLOQUEO = Duration.ofMinutes(15);

    private final Map<String, Registro> porCorreo = new ConcurrentHashMap<>();
    private final Map<String, Registro> porIp = new ConcurrentHashMap<>();

    public LimiteIntentos() {
    }

    private static final class Registro {
        int fallos;
        Instant inicioVentana;
        Instant bloqueadoHasta;
    }

    /** Minutos que faltan para poder intentar de nuevo, o 0 si no hay bloqueo. */
    public long minutosBloqueado(String correo, String ip) {
        Instant ahora = Instant.now();
        Duration resta = max(restante(porCorreo.get(clave(correo)), ahora), restante(porIp.get(ip), ahora));
        if (resta.isZero()) return 0;
        long minutos = (resta.getSeconds() + 59) / 60;
        return Math.max(minutos, 1);
    }

    public void registrarFallo(String correo, String ip) {
        Instant ahora = Instant.now();
        limpiarSiHaceFalta(ahora);
        sumar(porCorreo, clave(correo), MAX_POR_CORREO, ahora);
        sumar(porIp, ip, MAX_POR_IP, ahora);
    }

    public void registrarExito(String correo) {
        porCorreo.remove(clave(correo));
    }

    /** Texto "Intenta de nuevo en N minuto(s)." */
    public String textoMinutos(long minutos) {
        return minutos + (minutos == 1 ? " minuto." : " minutos.");
    }

    private void sumar(Map<String, Registro> mapa, String clave, int maximo, Instant ahora) {
        if (clave == null || clave.isEmpty()) return;
        mapa.compute(clave, (k, r) -> {
            if (r == null || r.inicioVentana.plus(VENTANA).isBefore(ahora)
                    || (r.bloqueadoHasta != null && r.bloqueadoHasta.isBefore(ahora))) {
                r = new Registro();
                r.inicioVentana = ahora;
            }
            r.fallos++;
            if (r.fallos >= maximo) {
                r.bloqueadoHasta = ahora.plus(BLOQUEO);
            }
            return r;
        });
    }

    private Duration restante(Registro r, Instant ahora) {
        if (r == null || r.bloqueadoHasta == null || !r.bloqueadoHasta.isAfter(ahora)) return Duration.ZERO;
        return Duration.between(ahora, r.bloqueadoHasta);
    }

    private Duration max(Duration a, Duration b) {
        return a.compareTo(b) >= 0 ? a : b;
    }

    private String clave(String correo) {
        return correo == null ? "" : correo.trim().toLowerCase();
    }

    /** Borra registros viejos para que la memoria no crezca sin limite. */
    private void limpiarSiHaceFalta(Instant ahora) {
        if (porCorreo.size() + porIp.size() < 10_000) return;
        Instant limite = ahora.minus(VENTANA.plus(BLOQUEO));
        porCorreo.values().removeIf(r -> r.inicioVentana.isBefore(limite));
        porIp.values().removeIf(r -> r.inicioVentana.isBefore(limite));
    }
}
