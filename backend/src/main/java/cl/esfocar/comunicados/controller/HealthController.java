package cl.esfocar.comunicados.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HealthController {

    @GetMapping("/")
    public Map<String, String> inicio() {
        return Map.of(
            "servicio", "esfocar-comunicados-api",
            "estado", "ok",
            "endpoint", "/api/comunicados"
        );
    }
}
