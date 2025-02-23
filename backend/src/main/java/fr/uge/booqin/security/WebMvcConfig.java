package fr.uge.booqin.security;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/// # Spring MVC Configuration for SPA Resources
///
/// This class configures Spring Boot to:
///
/// - Serve requests to `/spa/**` from the directory `classpath:/static/spa/`.
/// - Redirect any SPA route without an extension to `index.html`, allowing the front-end
/// framework (e.g., Vue.js) to handle client-side routing.
///
/// This prevents Spring Boot from returning a 404 error for SPA routes.
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/spa/assets/**")
                .addResourceLocations("classpath:/static/spa/assets/");
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/spa/{path:^(?!api|static|assets|.*\\.).*$}/**")
                .setViewName("forward:/spa/index.html");
    }
}