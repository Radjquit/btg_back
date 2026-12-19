package src.appname.controller;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping(value = "/public/healthcheck")
public class FrontPublicApiController {

  @GetMapping(value = "local")
  public ResponseEntity<String> healthCheckLocal() {
    String returnedValue =
        "test healthChecked local "
            + LocalTime.now(ZoneId.of("UTC")).format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    return ResponseEntity.ok().body(returnedValue);
  }

  @GetMapping(value = "vps")
  public ResponseEntity<String> healthCheckVps() {
    String returnedValue =
        "test healthChecked vps " + LocalTime.now(ZoneId.of("UTC")).format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    return ResponseEntity.ok().body(returnedValue);
  }
}
