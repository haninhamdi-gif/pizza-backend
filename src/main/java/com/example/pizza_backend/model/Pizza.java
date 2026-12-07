
package com.example.pizza_backend.model;

import jakarta.persistence.*;

@Entity
@Table(name = "pizza")
public class Pizza {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private String description;
    private double prix;
    private String image;
    private String pays;

    public Pizza() {
    }

    public Pizza(String nom, String description,
                 double prix, String image, String pays) {
        this.nom = nom;
        this.description = description;
        this.prix = prix;
        this.image = image;
        this.pays = pays;
    }

    public Long getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public String getDescription() {
        return description;
    }

    public double getPrix() {
        return prix;
    }

    public String getImage() {
        return image;
    }

    // Alias JSON compatibles avec les noms du frontend React.
    public String getName() {
        return nom;
    }

    public double getBasePrice() {
        return prix;
    }

    public String getCountry() {
        return pays;
    }

    public String getCategory() {
        return "Pizzas";
    }

    public String getPays() {
        return pays;
    }
}
