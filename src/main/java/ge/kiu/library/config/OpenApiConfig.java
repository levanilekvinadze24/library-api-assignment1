package ge.kiu.library.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger UI: http://localhost:8080/swagger-ui.html
 * The basicAuth scheme adds an Authorize button for protected endpoints.
 */
@Configuration
public class OpenApiConfig {

    public static final String BASIC_AUTH = "basicAuth";

    @Bean
    public OpenAPI libraryOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Library Management API")
                        .version("2.0.0")
                        .description("""
                                Secure RESTful web service for a library: Authors, Books, Categories and Reviews.

                                **Authentication:** HTTP Basic. Click **Authorize** and use the demo account
                                `user` / `user123`.

                                **Access rules:** GET requests and Swagger UI are public; `/api/profile` and
                                POST / PUT / DELETE require authentication. Errors are returned as JSON."""))
                .components(new Components().addSecuritySchemes(BASIC_AUTH, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("basic")
                        .description("Username and password of a user stored in the database")))
                .addSecurityItem(new SecurityRequirement().addList(BASIC_AUTH));
    }
}
