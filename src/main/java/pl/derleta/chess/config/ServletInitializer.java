package pl.derleta.chess.config;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import pl.derleta.chess.ChessRestApiApplication;

/**
 * ServletInitializer is a custom implementation of {@code SpringBootServletInitializer}
 * and serves as the entry point to configure the application when deployed on an external
 * servlet container.
 * <p>
 * This class overrides the {@code configure} method to provide the source configuration
 * class for the application to be initialized and run within the servlet container.
 * <p>
 * It is primarily used in scenarios where the application is not executed as a standalone
 * Spring Boot application, but rather deployed as a traditional WAR file.
 */
public class ServletInitializer extends SpringBootServletInitializer {

    /**
     * Configures the application when deployed to an external servlet container.
     * This method customizes the {@code SpringApplicationBuilder} by specifying the
     * primary application source for the Spring Boot application.
     *
     * @param application the {@code SpringApplicationBuilder} used to configure the application
     *                    within an external servlet container
     * @return the configured {@code SpringApplicationBuilder} instance, including the primary
     * Spring application source class
     */
    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(ChessRestApiApplication.class);
    }

}
