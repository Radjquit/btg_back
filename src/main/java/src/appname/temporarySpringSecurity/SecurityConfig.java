package src.appname.temporarySpringSecurity;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

  public static final String ACTUATOR_HEALTH = "/actuator/health";

  /** Health probes reachable without authentication. They only return the status. */
  static final String[] PUBLIC_HEALTH_PATHS = {
    ACTUATOR_HEALTH + "/liveness", ACTUATOR_HEALTH + "/readiness", ACTUATOR_HEALTH
  };

  /** Readiness with details. Requires authentication. */
  static final String PROTECTED_HEALTH_PATH = ACTUATOR_HEALTH + "/readiness-details";

  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) {
    http.authorizeHttpRequests(requests ->
        requests
            .requestMatchers(PUBLIC_HEALTH_PATHS)
            .permitAll()
            .requestMatchers(PROTECTED_HEALTH_PATH)
            .authenticated()
            .anyRequest()
            .authenticated());
    http.httpBasic(Customizer.withDefaults());
    return http.build();
  }
}
