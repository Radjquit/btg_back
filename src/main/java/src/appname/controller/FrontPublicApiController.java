package src.appname.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping(value = "/public")
public class FrontPublicApiController {

    @GetMapping(value = "/healthcheck")
    public ResponseEntity<String> healthCheck() {
        String returnedValue = "test healthChecked " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        return ResponseEntity.ok().body(returnedValue);
    }
}
