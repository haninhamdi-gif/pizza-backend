
package com.example.pizza_backend.repository;

import com.example.pizza_backend.model.Pizza;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PizzaRepository extends JpaRepository<Pizza, Long> {

    List<Pizza> findByPaysIgnoreCase(String pays);

}
