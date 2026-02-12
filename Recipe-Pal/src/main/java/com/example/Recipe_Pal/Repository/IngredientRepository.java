package com.example.Recipe_Pal.Repository;

import com.example.Recipe_Pal.Entity.Ingredient;
import com.example.Recipe_Pal.Entity.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IngredientRepository extends JpaRepository<Ingredient, Long> {

    Boolean existsByNameAndRecipe(String name,Recipe recipe);

    Recipe findByRecipe(Recipe recipe);
}