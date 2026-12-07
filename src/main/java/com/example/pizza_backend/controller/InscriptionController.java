package com.example.pizza_backend.controller;

import com.example.pizza_backend.model.Utilisateur;
import com.example.pizza_backend.model.Role;
import com.example.pizza_backend.repository.UtilisateurRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Locale;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class InscriptionController {

    private final UtilisateurRepository repository;

    private final BCryptPasswordEncoder encoder =
            new BCryptPasswordEncoder();

    public InscriptionController(UtilisateurRepository repository) {
        this.repository = repository;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(
            @RequestBody Map<String, String> data) {

        String nom = java.util.Objects.toString(data.get("nom"), "").trim();
        String email = java.util.Objects.toString(data.get("email"), "")
                .trim().toLowerCase(Locale.ROOT);
        String motDePasse = java.util.Objects.toString(data.get("motDePasse"),
                java.util.Objects.toString(data.get("password"), ""));
        String confirmation = java.util.Objects.toString(data.get("confirmation"), "");
        String adresse = java.util.Objects.toString(data.get("adresse"), "").trim();
        String ville = java.util.Objects.toString(data.get("ville"), "").trim();

        if (nom.isBlank()) {
            return ResponseEntity.badRequest().body(
                Map.of("message", "Le nom est obligatoire")
            );
        }

        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            return ResponseEntity.badRequest().body(
                Map.of("message", "Adresse email invalide")
            );
        }

        if (repository.existsByEmail(email)) {
            return ResponseEntity.status(409).body(
                Map.of("message", "Cet email est déjà utilisé")
            );
        }

        if (motDePasse.length() < 8 ||
            motDePasse.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            return ResponseEntity.badRequest().body(
                Map.of("message",
                    "Mot de passe : minimum 8 caractères et maximum 72 octets")
            );
        }

        if (!motDePasse.equals(confirmation)) {
            return ResponseEntity.badRequest().body(
                Map.of("message",
                    "Les mots de passe ne correspondent pas")
            );
        }

        Utilisateur utilisateur = new Utilisateur();

        utilisateur.setNom(nom);
        utilisateur.setAdresse(adresse);
        utilisateur.setVille(ville);
        utilisateur.setEmail(email);
        utilisateur.setMotDePasse(encoder.encode(motDePasse));
        utilisateur.setRole(Role.CLIENT);

        try {
            repository.save(utilisateur);
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            return ResponseEntity.status(409).body(
                Map.of("message", "Impossible de créer ce compte")
            );
        }

        return ResponseEntity.status(201).body(
            Map.of("message", "Compte créé avec succès")
        );
    }
}