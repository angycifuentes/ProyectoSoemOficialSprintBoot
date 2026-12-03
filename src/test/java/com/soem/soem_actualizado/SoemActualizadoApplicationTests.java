package com.soem.soem_actualizado;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Prueba basica (igual a la del proyecto guia): arranca toda la aplicacion.
 * Si pasa, significa que Spring encontro todas las clases, se conecto a la base
 * de datos soem_oficial y todas las consultas de los repositorios son validas.
 * Necesita MySQL/MariaDB encendido.
 */
@SpringBootTest
class SoemActualizadoApplicationTests {

    @Test
    void contextLoads() {
    }

}
