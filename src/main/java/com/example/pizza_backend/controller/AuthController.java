package com.example.pizza_backend.controller;

import com.example.pizza_backend.repository.UtilisateurRepository;
import com.example.pizza_backend.security.JwtService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Locale;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final UtilisateurRepository repository;
    private final JwtService jwtService;

    private final BCryptPasswordEncoder encoder =
            new BCryptPasswordEncoder();

    public AuthController(
            UtilisateurRepository repository,
            JwtService jwtService) {

        this.repository = repository;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody Map<String, String> data) {

        String email = data.get("email");
        String motDePasse = data.get("motDePasse");
        if (motDePasse == null) {
            motDePasse = data.get("password");
        }

        if (email == null || motDePasse == null ||
            email.isBlank() || motDePasse.isBlank()) {

            return ResponseEntity.badRequest().body(
                Map.of("message", "Champs obligatoires")
            );
        }

        var utilisateur = repository.findByEmail(
            email.trim().toLowerCase(Locale.ROOT)
        );

        if (utilisateur.isEmpty() ||
            !encoder.matches(
                motDePasse,
                utilisateur.get().getMotDePasse())) {

            return ResponseEntity.status(401).body(
                Map.of("message", "Identifiants incorrects")
            );
        }

        String token = jwtService.generateToken(
            utilisateur.get()
        );

        return ResponseEntity.ok(Map.of(
            "message", "Connexion réussie",
            "token", token,
            "nom", utilisateur.get().getNom() == null
                ? "" : utilisateur.get().getNom(),
            "email", utilisateur.get().getEmail(),
            "role", utilisateur.get().getRole().name()
        ));
    }

    @GetMapping("/me")
    public ResponseEntity<?> profil(
            @AuthenticationPrincipal Jwt jwt) {

        var utilisateur = repository.findByEmail(
            jwt.getSubject()
        );

        if (utilisateur.isEmpty()) {
            return ResponseEntity.status(401).body(
                Map.of("message", "Utilisateur introuvable")
            );
        }

        var user = utilisateur.get();

        return ResponseEntity.ok(Map.of(
            "nom", user.getNom() == null ? "" : user.getNom(),
            "email", user.getEmail(),
            "role", user.getRole().name()
        ));
    }
}