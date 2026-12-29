package src.appname.health;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(
    properties = {"spring.security.user.name=test", "spring.security.user.password=test"})
@AutoConfigureMockMvc
class HealthProbesTest {

  @Autowired private MockMvc mockMvc;

  @Test
  void liveness_unauthenticated_returnsStatusOnly() throws Exception {
    mockMvc
        .perform(get("/actuator/health/liveness"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("UP"))
        .andExpect(jsonPath("$.components").doesNotExist());
  }

  @Test
  void readiness_unauthenticated_returnsStatusOnly() throws Exception {
    mockMvc
        .perform(get("/actuator/health/readiness"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("UP"))
        .andExpect(jsonPath("$.components").doesNotExist());
  }

  @Test
  void readinessDetails_unauthenticated_isRejected() throws Exception {
    mockMvc.perform(get("/actuator/health/readiness-details")).andExpect(status().isUnauthorized());
  }

  @Test
  void readinessDetails_wrongPassword_isRejected() throws Exception {
    mockMvc
        .perform(get("/actuator/health/readiness-details").with(httpBasic("test", "wrong")))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void readinessDetails_authenticated_returnsDetails() throws Exception {
    mockMvc
        .perform(get("/actuator/health/readiness-details").with(httpBasic("test", "test")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("UP"))
        .andExpect(jsonPath("$.components.readinessState.status").value("UP"))
        .andExpect(jsonPath("$.components.db.details.database").value("H2"));
  }

  @Test
  void healthRoot_unauthenticated_isOk() throws Exception {
    mockMvc.perform(get("/actuator/health")).andExpect(status().isOk());
  }

  @Test
  void actuatorIndex_unauthenticated_isRejected() throws Exception {
    mockMvc.perform(get("/actuator")).andExpect(status().isUnauthorized());
  }

  @Test
  void actuatorIndex_authenticated_isNotFound() throws Exception {
    mockMvc
        .perform(get("/actuator").with(httpBasic("test", "test")))
        .andExpect(status().isNotFound());
  }

  // Authenticated on purpose: without login, security answers 401 whether the endpoint exists or
  // not
  @ParameterizedTest
  @ValueSource(
      strings = {
        "auditevents",
        "beans",
        "caches",
        "conditions",
        "configprops",
        "env",
        "flyway",
        "heapdump",
        "httpexchanges",
        "info",
        "liquibase",
        "logfile",
        "loggers",
        "mappings",
        "metrics",
        "prometheus",
        "quartz",
        "sbom",
        "scheduledtasks",
        "sessions",
        "shutdown",
        "startup",
        "threaddump"
      })
  void otherActuatorEndpoint_authenticated_isNotFound(String endpoint) throws Exception {
    mockMvc
        .perform(get("/actuator/{endpoint}", endpoint).with(httpBasic("test", "test")))
        .andExpect(status().isNotFound());
  }
}
