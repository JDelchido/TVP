package com.TVP.Turismo.Controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.TVP.Turismo.Repository.PaqueteRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/ping")
@RequiredArgsConstructor
public class PingController {

    private final PaqueteRepository paqueteRepository;

    @GetMapping("/")
    public String home() {
        return "TVP Turismo API";
    }

    @GetMapping("/healthz")
    public Map<String, String> healthz() {
        return Map.of("status", "ok");
    }

    @GetMapping("/db")
    public Map<String, Object> db() {
        long count = paqueteRepository.count();  // aquí forzamos a usar la BD
        return Map.of(
                "status", "ok",
                "paquetesCount", count
        );
    }
}
