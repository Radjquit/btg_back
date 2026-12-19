package src.appname.temporarySpringSecurity;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

  /** Health probes reachable without authentication. They only return the status. */
  static final String[] PUBLIC_HEALTH_PATHS = {
    "/actuator/health/liveness", "/actuator/health/readiness"
  };

  /** Readiness with details. Requires authentication. */
  static final String PROTECTED_HEALTH_PATH = "/actuator/health/readiness-details";

  /** Every other Actuator path: always denied (401 without a login, 403 with one). */
  static final String ACTUATOR_PATHS = "/actuator/**";

  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) {
    http.authorizeHttpRequests(requests ->
        requests
            .requestMatchers(PUBLIC_HEALTH_PATHS)
            .permitAll()
            .requestMatchers(PROTECTED_HEALTH_PATH)
            .authenticated()
            .requestMatchers(ACTUATOR_PATHS)
            .denyAll()
            .anyRequest()
            .authenticated());
    http.httpBasic(Customizer.withDefaults());
    return http.build();
  }
}
