package com.example.Recipe_Pal.HealthCheck;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/health")
public class HealthChecj {

    @GetMapping
    public String  healthCheck(){
        return "Healthcheck";
    }
}
