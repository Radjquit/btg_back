package src.appname.swagger;

import static org.hamcrest.Matchers.endsWith;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/** Swagger requires a login, and its URLs follow the prefix that Nginx removes. */
@SpringBootTest(
    properties = {"spring.security.user.name=test", "spring.security.user.password=test"})
@AutoConfigureMockMvc
class SwaggerTest {

  private static final String PREFIX_HEADER = "X-Forwarded-Prefix";

  @Autowired private MockMvc mockMvc;

  @ParameterizedTest
  @ValueSource(strings = {"/swagger-ui/index.html", "/v3/api-docs"})
  void swagger_unauthenticated_isRejected(String path) throws Exception {
    mockMvc.perform(get(path)).andExpect(status().isUnauthorized());
  }

  @ParameterizedTest
  @ValueSource(strings = {"/swagger-ui/index.html", "/v3/api-docs"})
  void swagger_wrongPassword_isRejected(String path) throws Exception {
    mockMvc
        .perform(get(path).with(httpBasic("test", "wrong")))
        .andExpect(status().isUnauthorized());
  }

  @ParameterizedTest
  @ValueSource(strings = {"/swagger-ui/index.html", "/v3/api-docs"})
  void swagger_authenticated_isOk(String path) throws Exception {
    mockMvc.perform(get(path).with(httpBasic("test", "test"))).andExpect(status().isOk());
  }

  @Test
  void swaggerConfig_forwardedPrefix_returnsPrefixedUrls() throws Exception {
    mockMvc
        .perform(
            get("/v3/api-docs/swagger-config")
                .with(httpBasic("test", "test"))
                .header(PREFIX_HEADER, "/api"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.url").value("/api/v3/api-docs"))
        .andExpect(jsonPath("$.configUrl").value("/api/v3/api-docs/swagger-config"));
  }

  @Test
  void swaggerConfig_noForwardedPrefix_returnsUrlsWithoutPrefix() throws Exception {
    mockMvc
        .perform(get("/v3/api-docs/swagger-config").with(httpBasic("test", "test")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.url").value("/v3/api-docs"))
        .andExpect(jsonPath("$.configUrl").value("/v3/api-docs/swagger-config"));
  }

  @Test
  void swaggerShortcut_forwardedPrefix_redirectsToPrefixedPage() throws Exception {
    mockMvc
        .perform(
            get("/swagger-ui.html").with(httpBasic("test", "test")).header(PREFIX_HEADER, "/api"))
        .andExpect(status().is3xxRedirection())
        .andExpect(header().string("Location", endsWith("/api/swagger-ui/index.html")));
  }

  @Test
  void apiDocs_authenticated_listsHealthRoutes() throws Exception {
    mockMvc
        .perform(get("/v3/api-docs").with(httpBasic("test", "test")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.paths['/actuator/health'].get.responses['200']").exists())
        .andExpect(jsonPath("$.paths['/actuator/health'].get.responses['503']").exists())
        .andExpect(jsonPath("$.paths['/actuator/health/liveness'].get.responses['200']").exists())
        .andExpect(jsonPath("$.paths['/actuator/health/readiness'].get.responses['200']").exists())
        .andExpect(jsonPath("$.paths['/actuator/health/readiness'].get.responses['503']").exists())
        .andExpect(
            jsonPath("$.paths['/actuator/health/readiness-details'].get.responses['200']").exists())
        .andExpect(
            jsonPath("$.paths['/actuator/health/readiness-details'].get.responses['401']").exists())
        .andExpect(
            jsonPath("$.paths['/actuator/health/readiness-details'].get.responses['503']")
                .exists());
  }
}
