
package com.example.pizza_backend.controller;

import com.example.pizza_backend.model.Pizza;
import com.example.pizza_backend.repository.PizzaRepository;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/pizzas")
@CrossOrigin(origins = "http://localhost:5173")
public class PizzaController {

    private final PizzaRepository repository;

    public PizzaController(PizzaRepository repository) {
        this.repository = repository;
    }

    // Consulter toutes les pizzas
    @GetMapping
    public List<Pizza> consulterMenu() {
        return repository.findAll();
    }

    // Filtrer les pizzas par pays
    @GetMapping("/pays/{pays}")
    public List<Pizza> filtrerParPays(
            @PathVariable String pays) {

        return repository.findByPaysIgnoreCase(pays);
    }

    // Consulter les détails d'une pizza
    @GetMapping("/{id}")
    public Pizza consulterDetails(@PathVariable Long id) {

        return repository.findById(id)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Pizza introuvable"
                )
            );
    }
}
