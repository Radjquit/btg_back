package src.appname.temporarySpringSecurity;

import org.springframework.boot.health.actuate.endpoint.HealthEndpoint;
import org.springframework.boot.security.autoconfigure.actuate.web.servlet.EndpointRequest;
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

  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) {
    http.authorizeHttpRequests(requests ->
        requests
            .requestMatchers(PUBLIC_HEALTH_PATHS)
            .permitAll()
            .requestMatchers(EndpointRequest.to(HealthEndpoint.class))
            .authenticated()
            .anyRequest()
            .authenticated());
    http.httpBasic(Customizer.withDefaults());
    return http.build();
  }
}
