package src.appname.health;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.zaxxer.hikari.HikariDataSource;
import java.sql.SQLException;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

/** Readiness must report DOWN (HTTP 503) when the database is unreachable. */
@SpringBootTest(
    properties = {"spring.security.user.name=test", "spring.security.user.password=test"})
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class HealthProbesDatabaseDownTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private DataSource dataSource;

  @BeforeEach
  void closeConnectionPool() throws SQLException {
    dataSource.unwrap(HikariDataSource.class).close();
  }

  @Test
  void readiness_databaseDown_returnsServiceUnavailableWithoutDetails() throws Exception {
    mockMvc
        .perform(get("/actuator/health/readiness"))
        .andExpect(status().isServiceUnavailable())
        .andExpect(jsonPath("$.status").value("DOWN"))
        .andExpect(jsonPath("$.components").doesNotExist());
  }

  @Test
  void readinessDetails_databaseDown_showsDbDown() throws Exception {
    mockMvc
        .perform(get("/actuator/health/readiness-details").with(httpBasic("test", "test")))
        .andExpect(status().isServiceUnavailable())
        .andExpect(jsonPath("$.status").value("DOWN"))
        .andExpect(jsonPath("$.components.db.status").value("DOWN"))
        .andExpect(jsonPath("$.components.db.details.error").exists())
        .andExpect(jsonPath("$.components.readinessState.status").value("UP"));
  }

  @Test
  void liveness_databaseDown_staysUp() throws Exception {
    mockMvc
        .perform(get("/actuator/health/liveness"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("UP"));
  }
}
