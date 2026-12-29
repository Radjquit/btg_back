package src.appname.health;

import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Adds the health routes to Swagger. Spring Boot serves the ones under /actuator/health through one
 * generic route, which springdoc can't list, so all of them are declared here.
 */
@Configuration
public class HealthOpenApiConfig {

  @Bean
  public OpenApiCustomizer healthRoutes() {
    return openApi ->
        openApi
            .path(
                HealthPaths.HEALTH,
                get("health", "Is the application healthy?", upOrDownResponses()))
            .path(
                HealthPaths.LIVENESS,
                get(
                    "liveness",
                    "Is the application running?",
                    new ApiResponses().addApiResponse("200", up())))
            .path(
                HealthPaths.READINESS,
                get("readiness", "Can the application answer requests?", upOrDownResponses()))
            .path(
                HealthPaths.READINESS_DETAILS,
                get(
                    "readinessDetails",
                    "Readiness with the state of each component. Requires a login.",
                    upOrDownResponses().addApiResponse("401", response("Login missing or wrong"))));
  }

  private static PathItem get(String operationId, String summary, ApiResponses responses) {
    return new PathItem()
        .get(
            new Operation()
                .addTagsItem("Actuator")
                .operationId(operationId)
                .summary(summary)
                .responses(responses));
  }

  private static ApiResponses upOrDownResponses() {
    return new ApiResponses().addApiResponse("200", up()).addApiResponse("503", response("Not UP"));
  }

  private static ApiResponse up() {
    return response("UP");
  }

  private static ApiResponse response(String description) {
    return new ApiResponse().description(description);
  }
}
