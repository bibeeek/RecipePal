package com.example.Recipe_Pal.Repository;

import com.example.Recipe_Pal.Entity.Recipe;
import com.example.Recipe_Pal.Entity.RecipeSteps;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RecipeStepsRepository extends JpaRepository<RecipeSteps, Long> {

    boolean existsByRecipeAndStepNumber(Recipe recipe,Integer stepNumber);

    void deleteAllByRecipe(Recipe recipe);
}