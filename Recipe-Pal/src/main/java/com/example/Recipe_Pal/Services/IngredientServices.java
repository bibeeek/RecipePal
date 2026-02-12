package com.example.Recipe_Pal.Services;

import com.example.Recipe_Pal.Entity.Ingredient;
import com.example.Recipe_Pal.Entity.Recipe;
import com.example.Recipe_Pal.Exceptions.ResourceNotFoundException;
import com.example.Recipe_Pal.Repository.IngredientRepository;
import com.example.Recipe_Pal.Repository.RecipeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class IngredientServices {

    @Autowired
    private IngredientRepository ingredientRepository;

    @Autowired
    private RecipeRepository recipeRepository;

    public void addSingleIngredient(Long recipeId, Ingredient ingredient) {

        Recipe recipe = recipeRepository.findById(recipeId).orElseThrow(() -> new ResourceNotFoundException("Recipe Not Found"));

        if (ingredientRepository.existsByNameAndRecipe(ingredient.getName(),recipe)){
            throw new ResourceNotFoundException("Ingredient Already Exists in This Recipe");
        }

      validateIngredient(ingredient);

        Ingredient ingredient1 = Ingredient.builder().name(ingredient.getName())
                .unit(ingredient.getUnit())
                .quantity(ingredient.getQuantity())
                .recipe(recipe).build();

        //adding to list
        recipe.getIngredients().add(ingredient1);

        //saving parent so child also saved
        recipeRepository.save(recipe);

    }

    public void batchIngredientAdd(Long recipeId, List<Ingredient> ingredients) {
        Recipe recipe = recipeRepository.findById(recipeId).orElseThrow(() -> new ResourceNotFoundException("Recipe Not Found"));


        for (Ingredient i : ingredients) {
            if (ingredientRepository.existsByNameAndRecipe(i.getName(),recipe)){
                throw new ResourceNotFoundException("Ingredient Already Exists for this recipe ");
            }
            validateIngredient(i);
            Ingredient ingredient = Ingredient.builder().name(i.getName())
                    .unit(i.getUnit())
                    .quantity(i.getQuantity())
                    .recipe(recipe)
                    .build();
            recipe.getIngredients().add(ingredient);

        }

        recipeRepository.save(recipe);
    }
    public Ingredient updateIngredient(Long ingredientId, Ingredient upIngredient) {

        Ingredient ingredient = ingredientRepository.findById(ingredientId)
                .orElseThrow(() -> new ResourceNotFoundException("Ingredient not found"));

        if (upIngredient.getName() != null && !upIngredient.getName().isBlank()) {
            ingredient.setName(upIngredient.getName());
        }

        if (upIngredient.getQuantity() != null && upIngredient.getQuantity() > 0) {
            ingredient.setQuantity(upIngredient.getQuantity());
        }

        if (upIngredient.getUnit() != null) {
            ingredient.setUnit(upIngredient.getUnit());
        }

        return ingredientRepository.save(ingredient);
    }

    public void deleteIngredient(Long ingredientId){
       ingredientRepository.findById(ingredientId).orElseThrow(() -> new RuntimeException("Ingredient Not Found"));
        ingredientRepository.deleteById(ingredientId);
    }


    private void validateIngredient(Ingredient ingredient) {
        if (ingredient.getQuantity() == null || ingredient.getQuantity() <= 0) {
            throw new ResourceNotFoundException("Quantity must be greater than 0");
        }
        if (ingredient.getName() == null || ingredient.getName().isBlank()) {
            throw new ResourceNotFoundException("Ingredient name required");
        }
    }





}
