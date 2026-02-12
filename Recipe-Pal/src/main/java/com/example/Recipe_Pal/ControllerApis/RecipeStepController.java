package com.example.Recipe_Pal.ControllerApis;

import com.example.Recipe_Pal.Entity.RecipeSteps;
import com.example.Recipe_Pal.Exceptions.ApiResponse;
import com.example.Recipe_Pal.Services.RecipeStepServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/recipeStep")
public class RecipeStepController {

    @Autowired
    private RecipeStepServices recipeStepServices;

    @PostMapping("/single/{recipeId}")
    public ResponseEntity<ApiResponse<Void>> addSingleRecipeStep(
            @PathVariable Long recipeId,
            @RequestBody RecipeSteps recipeSteps
    ) {
        recipeStepServices.addSingleRecipeStep(recipeId, recipeSteps);
        ApiResponse<Void> response = new ApiResponse<>(
                HttpStatus.CREATED.value(),
                "Recipe step added successfully",
                LocalDateTime.now(),
                null
        );
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/{recipeId}")
    public ResponseEntity<ApiResponse<Void>> addBatchRecipeStep(
            @PathVariable Long recipeId,
            @RequestBody List<RecipeSteps> recipeSteps
    ) {
        recipeStepServices.addBatchRecipeSteps(recipeId, recipeSteps);
        ApiResponse<Void> response = new ApiResponse<>(
                HttpStatus.CREATED.value(),
                "Batch recipe steps added successfully",
                LocalDateTime.now(),
                null
        );
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PatchMapping("/{recipeStepId}")
    public ResponseEntity<ApiResponse<RecipeSteps>> updateRecipeStep(
            @PathVariable Long recipeStepId,
            @RequestBody RecipeSteps recipeSteps
    ) {
        RecipeSteps updated = recipeStepServices.updateRecipeStep(recipeStepId, recipeSteps);
        ApiResponse<RecipeSteps> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Recipe step updated successfully",
                LocalDateTime.now(),
                updated
        );
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @DeleteMapping("/{recipeStepId}")
    public ResponseEntity<ApiResponse<Void>> deleteRecipeStep(
            @PathVariable Long recipeStepId
    ) {
        recipeStepServices.deleteRecipeStepById(recipeStepId);
        ApiResponse<Void> response = new ApiResponse<>(
                HttpStatus.NO_CONTENT.value(),
                "Recipe step deleted successfully",
                LocalDateTime.now(),
                null
        );
        return new ResponseEntity<>(response, HttpStatus.NO_CONTENT);
    }

    @DeleteMapping("/recipe/{recipeId}")
    public ResponseEntity<ApiResponse<Void>> deleteAllStepsByRecipe(
            @PathVariable Long recipeId
    ) {
        recipeStepServices.deleteAllById(recipeId);
        ApiResponse<Void> response = new ApiResponse<>(
                HttpStatus.NO_CONTENT.value(),
                "All steps for recipe deleted successfully",
                LocalDateTime.now(),
                null
        );
        return new ResponseEntity<>(response, HttpStatus.NO_CONTENT);
    }
}
