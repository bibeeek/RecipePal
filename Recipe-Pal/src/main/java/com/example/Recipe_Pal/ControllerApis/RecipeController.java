package com.example.Recipe_Pal.ControllerApis;

import com.example.Recipe_Pal.Dtos.RecipeRequestDto;
import com.example.Recipe_Pal.Dtos.RecipeResponseDto;
import com.example.Recipe_Pal.Entity.Recipe;
import com.example.Recipe_Pal.Exceptions.ApiResponse;
import com.example.Recipe_Pal.Services.RecipeServices;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
@RestController
@RequestMapping("/recipe")
public class RecipeController {

    @Autowired
    private RecipeServices recipeServices;

    @PostMapping
    public ResponseEntity<ApiResponse<Recipe>> createRecipe(@Valid @RequestBody RecipeRequestDto requestDto) {
        Recipe recipe = recipeServices.addNewRecipe(requestDto);
        ApiResponse<Recipe> response = new ApiResponse<>(
                HttpStatus.CREATED.value(),
                "Recipe created successfully",
                LocalDateTime.now(),
                recipe
        );
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/getAllRecipe")
    public ResponseEntity<ApiResponse<List<RecipeResponseDto>>> getAllRecipe(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        List<RecipeResponseDto> allRecipe = recipeServices.getAllRecipe(page,size);
        ApiResponse<List<RecipeResponseDto>> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Recipes fetched successfully",
                LocalDateTime.now(),
                allRecipe
        );
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @DeleteMapping("/user/{foodname}")
    public ResponseEntity<ApiResponse<Void>> deleteRecipeForTheUserThatCreatedIt(@PathVariable String foodname){
        recipeServices.deleteRecipeByNameForThatUser(foodname);

        ApiResponse<Void> response=new ApiResponse<>(
                HttpStatus.NO_CONTENT.value(),
                "recipe Deleted Successfully",
                LocalDateTime.now(),
                null
        );
     return new ResponseEntity<>(response,HttpStatus.NO_CONTENT);
    }


    @PatchMapping("/{name}")
    public ResponseEntity<ApiResponse<Recipe>> updateRecipe(
            @RequestBody Recipe recipe,
            @PathVariable String name
    ) {
        Recipe updatedRecipe = recipeServices.updateRecipe(recipe, name);
        ApiResponse<Recipe> response = new ApiResponse<>(
                HttpStatus.OK.value(),
                "Recipe updated successfully",
                LocalDateTime.now(),
                updatedRecipe
        );
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @DeleteMapping("/{recipeName}")
    public ResponseEntity<ApiResponse<Void>> deleteRecipe(@PathVariable String recipeName) {
        recipeServices.deleteRecipeByName(recipeName);
        ApiResponse<Void> response = new ApiResponse<>(
                HttpStatus.NO_CONTENT.value(),
                "Recipe deleted successfully",
                LocalDateTime.now(),
                null
        );
        return new ResponseEntity<>(response, HttpStatus.NO_CONTENT);
    }

    @GetMapping("/userrecipe")
    public ResponseEntity<ApiResponse<List<RecipeResponseDto>>> getAllRecipeOfUser(){
        List<RecipeResponseDto> allRecipeOfUser = recipeServices.getAllRecipeOfUser();
        ApiResponse<List<RecipeResponseDto>> response=new ApiResponse<>(
                HttpStatus.OK.value(),
                "Recipe Fetched Successfully",
                LocalDateTime.now(),
                allRecipeOfUser
        );
        return new ResponseEntity<>(response,HttpStatus.OK);
    }
}
