package com.soem.soem_actualizado;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase principal de SOEM Oficial en Spring Boot.
 *
 * En NetBeans el proyecto se desplegaba en GlassFish. Aqui Spring Boot trae su
 * propio servidor (Tomcat embebido): basta con ejecutar este metodo main
 * (boton verde "Run" de IntelliJ) y la tienda queda en http://localhost:8080
 *
 * @SpringBootApplication busca automaticamente todas las clases de este paquete
 * y sus subpaquetes (entity, repository, service, controller, config, seguridad).
 */
@SpringBootApplication
public class SoemActualizadoApplication {

    public static void main(String[] args) {
        SpringApplication.run(SoemActualizadoApplication.class, args);
    }

}
