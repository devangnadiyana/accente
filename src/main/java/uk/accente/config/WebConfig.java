package uk.accente.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Lets the front end call this API from a browser.
 *
 * A browser won't let a page from one address read answers from another unless the second
 * one allows it. That rule is called CORS, and this class is where the allowed addresses are
 * set. They come from accente.cors.origins, separated by commas.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final String[] allowedOrigins;

    public WebConfig(@Value("${accente.cors.origins:http://localhost:5173}") String origins) {
        this.allowedOrigins = origins.trim().split("\\s*,\\s*");
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET", "POST")
                .allowedHeaders("*")
                // A browser hides our own response headers from a page at another address unless they
                // are named here.
                .exposedHeaders("X-Accente-Placeholder");
    }
}
