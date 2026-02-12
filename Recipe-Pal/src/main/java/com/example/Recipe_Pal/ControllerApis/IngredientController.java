package com.example.Recipe_Pal.ControllerApis;


import com.example.Recipe_Pal.Entity.Ingredient;
import com.example.Recipe_Pal.Exceptions.ApiResponse;
import com.example.Recipe_Pal.Services.IngredientServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/ingredient")
public class IngredientController {

    @Autowired
    private IngredientServices ingredientServices;

    @PostMapping("/single/{recipeId}")
    public ResponseEntity<ApiResponse<Void>> addIngredient(
            @PathVariable Long recipeId,
            @RequestBody Ingredient ingredient
    ) {
        ingredientServices.addSingleIngredient(recipeId, ingredient);
        ApiResponse<Void> response = new ApiResponse<>(
                HttpStatus.CREATED.value(),
                "Ingredient added successfully",
                LocalDateTime.now(),
                null
        );
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/{recipeId}")
    public ResponseEntity<ApiResponse<Void>> addBatchIngredient(
            @PathVariable Long recipeId,
            @RequestBody List<Ingredient> ingredients
    ) {
        ingredientServices.batchIngredientAdd(recipeId, ingredients);
        ApiResponse<Void> response = new ApiResponse<>(
                HttpStatus.CREATED.value(),
                "Batch ingredients added successfully",
                LocalDateTime.now(),
                null
        );
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PatchMapping("/{ingredientId}")
    public ResponseEntity<ApiResponse<Ingredient>> updateIngredient(
            @PathVariable Long ingredientId,
            @RequestBody Ingredient ingredient
    ) {
        Ingredient updated = ingredientServices.updateIngredient(ingredientId, ingredient);
        ApiResponse<Ingredient> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Ingredient updated successfully",
                LocalDateTime.now(),
                updated
        );
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @DeleteMapping("/{ingredientId}")
    public ResponseEntity<ApiResponse<Void>> deleteIngredient(@PathVariable Long ingredientId) {
        ingredientServices.deleteIngredient(ingredientId);
        ApiResponse<Void> response = new ApiResponse<>(
                HttpStatus.NO_CONTENT.value(),
                "Ingredient deleted successfully",
                LocalDateTime.now(),
                null
        );
        return new ResponseEntity<>(response, HttpStatus.NO_CONTENT);
    }
}
