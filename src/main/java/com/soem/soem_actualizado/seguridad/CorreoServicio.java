package com.soem.soem_actualizado.seguridad;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.io.UnsupportedEncodingException;
import java.util.Properties;
import java.util.concurrent.CompletableFuture;
import org.springframework.stereotype.Service;

/**
 * Envio de correos con Gmail (SMTP), usando Jakarta Mail (en NetBeans lo traia GlassFish;
 * aqui lo trae la dependencia angus-mail del pom.xml). Misma logica que Seguridad.CorreoServicio.
 *
 * El correo y la "contraseña de aplicacion" de Gmail se ponen en
 * src/main/resources/configuracion-privada.properties (NO se comparte).
 * Si no hay correo configurado, funciona en MODO PRUEBA: no envia nada y
 * escribe el mensaje en la consola de IntelliJ (ventana "Run").
 */
@Service
public class CorreoServicio {

    private final ConfiguracionPrivada configuracionPrivada;

    public CorreoServicio(ConfiguracionPrivada configuracionPrivada) {
        this.configuracionPrivada = configuracionPrivada;
    }

    /** true si hay un Gmail configurado para enviar correos de verdad. */
    public boolean configurado() {
        return !configuracionPrivada.correoUsuario().isEmpty() && !configuracionPrivada.correoClave().isEmpty();
    }

    /**
     * Envia el correo en segundo plano. Asi la pagina responde igual de rapido
     * exista o no la cuenta (no se puede adivinar que correos estan registrados).
     */
    public void enviarEnSegundoPlano(String para, String asunto, String texto, String nombreTienda) {
        String usuario = configuracionPrivada.correoUsuario();
        String clave = configuracionPrivada.correoClave();
        boolean listo = configurado();
        CompletableFuture.runAsync(() -> {
            if (!listo) {
                System.out.println("\n===================== MODO PRUEBA: CORREO NO ENVIADO =====================\n"
                        + "(Configura tu Gmail en src/main/resources/configuracion-privada.properties para enviarlo de verdad)\n"
                        + "Para:   " + para + "\n"
                        + "Asunto: " + asunto + "\n"
                        + texto + "\n"
                        + "==========================================================================\n");
                return;
            }
            enviar(usuario, clave, para, asunto, texto, nombreTienda);
        });
    }

    private static void enviar(String usuario, String clave, String para, String asunto, String texto, String nombreTienda) {
        Properties p = new Properties();
        p.put("mail.smtp.host", "smtp.gmail.com");
        p.put("mail.smtp.port", "587");
        p.put("mail.smtp.auth", "true");
        p.put("mail.smtp.starttls.enable", "true");
        p.put("mail.smtp.starttls.required", "true");
        p.put("mail.smtp.connectiontimeout", "10000");
        p.put("mail.smtp.timeout", "10000");
        p.put("mail.smtp.writetimeout", "10000");
        Session sesion = Session.getInstance(p, new jakarta.mail.Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(usuario, clave);
            }
        });
        try {
            MimeMessage m = new MimeMessage(sesion);
            m.setFrom(new InternetAddress(usuario, nombreTienda, "UTF-8"));
            m.setRecipients(Message.RecipientType.TO, InternetAddress.parse(para));
            m.setSubject(asunto, "UTF-8");
            m.setText(texto, "UTF-8");
            Transport.send(m);
            System.out.println("Correo enviado a " + para);
        } catch (MessagingException | UnsupportedEncodingException e) {
            System.err.println("No se pudo enviar el correo a " + para + ": " + e.getMessage());
        }
    }
}
