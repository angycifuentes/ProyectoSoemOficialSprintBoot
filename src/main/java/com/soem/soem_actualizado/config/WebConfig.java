package com.soem.soem_actualizado.config;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Configuracion web de Spring MVC.
 *
 * 1) Imagenes /assets/**: primero busca en la carpeta "uploads/assets" (las imagenes que
 *    subes desde el panel de administracion) y luego en src/main/resources/static/assets
 *    (las imagenes que ya traia el proyecto). Asi la ruta guardada en la base de datos
 *    ("assets/productos/archivo.jpg") funciona igual que en NetBeans.
 *
 * 2) Registra DatosVistaInterceptor, que hace lo que antes hacian header.jsp y footer.jsp
 *    (cargar categorias del menu, identidad de la tienda, contador de favoritos, etc.).
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final DatosVistaInterceptor datosVistaInterceptor;
    private final String carpetaSubidas;

    public WebConfig(DatosVistaInterceptor datosVistaInterceptor,
                     @Value("${soem.carpeta-subidas}") String carpetaSubidas) {
        this.datosVistaInterceptor = datosVistaInterceptor;
        this.carpetaSubidas = carpetaSubidas;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path assetsSubidos = Paths.get(carpetaSubidas, "assets").toAbsolutePath().normalize();
        try {
            Files.createDirectories(assetsSubidos);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo crear la carpeta de imagenes " + assetsSubidos, e);
        }
        String ubicacion = assetsSubidos.toUri().toString();
        if (!ubicacion.endsWith("/")) {
            ubicacion = ubicacion + "/";
        }
        registry.addResourceHandler("/assets/**")
                .addResourceLocations(ubicacion, "classpath:/static/assets/");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(datosVistaInterceptor)
                .excludePathPatterns("/error", "/css/**", "/assets/**", "/index.html");
    }
}
