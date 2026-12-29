package src.appname.temporarySpringSecurity;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import src.appname.health.HealthPaths;

@Configuration
public class SecurityConfig {

  /** Health probes reachable without authentication. They only return the status. */
  static final String[] PUBLIC_HEALTH_PATHS = {
    HealthPaths.LIVENESS, HealthPaths.READINESS, HealthPaths.HEALTH
  };

  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) {
    http.authorizeHttpRequests(requests ->
        requests
            .requestMatchers(PUBLIC_HEALTH_PATHS)
            .permitAll()
            .requestMatchers(HealthPaths.READINESS_DETAILS)
            .authenticated()
            .anyRequest()
            .authenticated());
    http.httpBasic(Customizer.withDefaults());
    return http.build();
  }
}
