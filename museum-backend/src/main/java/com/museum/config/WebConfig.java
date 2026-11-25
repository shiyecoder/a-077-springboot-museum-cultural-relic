package com.museum.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${file.upload.path}")
    private String uploadPath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 配置静态资源访问路径
        String path = uploadPath;
        // 确保路径以斜杠结尾
        if (!path.endsWith("/") && !path.endsWith("\\")) {
            path = path + "/";
        }
        // 将Windows路径分隔符统一为/
        path = path.replace("\\", "/");
        
        // 配置静态资源访问路径
        // 由于context-path是/api，所以实际访问路径是 /api/uploads/**
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + path);
    }
}

