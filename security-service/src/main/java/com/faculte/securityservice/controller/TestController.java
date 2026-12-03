
package com.faculte.securityservice.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    // Test d'accès à une ressource protégée
    @GetMapping("/test")
    public String test() {
        return " Bonjoure: Accès autorisé ! Le token JWT est valide.";
    }
}
