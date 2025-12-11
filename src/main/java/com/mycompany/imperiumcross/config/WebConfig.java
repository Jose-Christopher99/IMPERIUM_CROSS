package com.mycompany.imperiumcross.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.SessionLocaleResolver;

import java.nio.file.Paths;
import java.util.Locale;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {

        String perfilPath = Paths.get(System.getProperty("user.dir"), "uploads", "perfiles")
                                 .toAbsolutePath()
                                 .toUri()
                                 .toString();

        String productoPath = Paths.get(System.getProperty("user.dir"), "uploads", "productos")
                                   .toAbsolutePath()
                                   .toUri()
                                   .toString();

        System.out.println("Perfil Path: " + perfilPath);
        System.out.println("Producto Path: " + productoPath);

        registry.addResourceHandler("/uploads/perfiles/**")
                .addResourceLocations(perfilPath);

        registry.addResourceHandler("/uploads/productos/**")
                .addResourceLocations(productoPath);
    }

    @Bean
    public LocaleResolver localeResolver() {
        SessionLocaleResolver localeResolver = new SessionLocaleResolver();
        localeResolver.setDefaultLocale(new Locale("es", "PE"));
        return localeResolver;
    }
}
