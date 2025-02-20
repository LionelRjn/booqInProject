package fr.uge.booqin.security;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/spa/**")
                .addResourceLocations("classpath:/static/spa/");
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        // Capture les routes SPA et redirige vers index.html
        registry.addViewController("/spa/{path:[^\\.]*}").setViewName("forward:/spa/index.html");
    }
}