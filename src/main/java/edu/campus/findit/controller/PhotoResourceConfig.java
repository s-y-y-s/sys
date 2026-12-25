package edu.campus.findit.controller;

import java.nio.file.Paths;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class PhotoResourceConfig implements WebMvcConfigurer {
    @Override public void addResourceHandlers(ResourceHandlerRegistry registry){
        String dir=System.getenv().getOrDefault("FINDIT_UPLOAD_DIR","uploads/items");
        String location=Paths.get(dir).toAbsolutePath().normalize().toUri().toString();
        registry.addResourceHandler("/uploads/items/**").addResourceLocations(location);
    }
}
