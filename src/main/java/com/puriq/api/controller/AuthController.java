
package com.puriq.api.controller;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.puriq.api.service.TokenService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final TokenService tokenService;

    public AuthController(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    // Generar token
    @PostMapping(value = "/token",
                 produces = "text/plain")
    public ResponseEntity<String> generarToken(
            Authentication authentication) {

        String correo = authentication.getName();

        String token = tokenService.generar(correo);

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(token);
    }

    // Cerrar sesion y revocar token
    @PostMapping("/logout")
    public ResponseEntity<Void> cerrarSesion(
            @RequestHeader(value = "Authorization",
                           required = false) String header) {

        if (header == null || !header.startsWith("Bearer ")) {
            return ResponseEntity.badRequest().build();
        }

        String token = header.substring(7);

        tokenService.revocar(token);

        return ResponseEntity.noContent().build();
    }
}
