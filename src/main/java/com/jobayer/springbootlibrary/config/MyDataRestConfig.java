package com.jobayer.springbootlibrary.config;

import com.jobayer.springbootlibrary.entity.Book;
import com.jobayer.springbootlibrary.entity.Review;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.rest.core.config.RepositoryRestConfiguration;
import org.springframework.data.rest.webmvc.config.RepositoryRestConfigurer;
import org.springframework.http.HttpMethod;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

import java.util.List;

/**
 * Only Book and Review are exported by Spring Data REST, and only for reads.
 * Every other repository is annotated with @RepositoryRestResource(exported = false).
 */
@Configuration
public class MyDataRestConfig implements RepositoryRestConfigurer {

    private static final HttpMethod[] WRITE_METHODS = {HttpMethod.POST, HttpMethod.PATCH, HttpMethod.DELETE, HttpMethod.PUT};

    private final List<String> allowedOrigins;

    public MyDataRestConfig(@Value("${app.cors.allowed-origins}") List<String> allowedOrigins) {
        this.allowedOrigins = allowedOrigins;
    }

    @Override
    public void configureRepositoryRestConfiguration(RepositoryRestConfiguration config, CorsRegistry cors) {
        config.exposeIdsFor(Book.class, Review.class);

        disableWrites(Book.class, config);
        disableWrites(Review.class, config);

        cors.addMapping(config.getBasePath() + "/**")
                .allowedOrigins(allowedOrigins.toArray(String[]::new));
    }

    private void disableWrites(Class<?> domainType, RepositoryRestConfiguration config) {
        config.getExposureConfiguration()
                .forDomainType(domainType)
                .withItemExposure((metadata, httpMethods) -> httpMethods.disable(WRITE_METHODS))
                .withCollectionExposure((metadata, httpMethods) -> httpMethods.disable(WRITE_METHODS));
    }
}
