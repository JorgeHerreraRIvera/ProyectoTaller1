package com.proyecto.biblioteca.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

@Configuration
public class FotosConfig implements WebMvcConfigurer {

    @Value("${biblioteca.fotos.directorio}")
    private String directorioFotos;

    @Override
    public void addResourceHandlers(
            ResourceHandlerRegistry registry) {

        String ubicacion = Path.of(directorioFotos)
                .toAbsolutePath()
                .normalize()
                .toUri()
                .toString();

        registry
            .addResourceHandler("/misFotos/**")
            .addResourceLocations(ubicacion);
    }
}