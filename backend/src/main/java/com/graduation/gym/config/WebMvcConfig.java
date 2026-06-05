package com.graduation.gym.config;

import com.graduation.gym.auth.AuthInterceptor;
import java.io.File;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    private final AuthInterceptor authInterceptor;
    private final FileStorageProperties fileStorageProperties;

    public WebMvcConfig(AuthInterceptor authInterceptor, FileStorageProperties fileStorageProperties) {
        this.authInterceptor = authInterceptor;
        this.fileStorageProperties = fileStorageProperties;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor).addPathPatterns("/**");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = "file:" + fileStorageProperties.getUploadDir() + File.separator;
        registry.addResourceHandler("/uploads/**").addResourceLocations(location.replace("\\", "/"));
    }
}
