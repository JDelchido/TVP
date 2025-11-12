package com.TVP.Turismo.Controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class PingController {
    @GetMapping("/")
    public String home() { return "TVP Turismo API"; }

    @GetMapping("/healthz")
    public Map<String, String> healthz() { return Map.of("status", "ok"); }
}
