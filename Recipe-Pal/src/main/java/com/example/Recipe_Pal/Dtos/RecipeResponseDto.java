package com.example.Recipe_Pal.Dtos;

import com.example.Recipe_Pal.Entity.Ingredient;
import com.example.Recipe_Pal.Entity.RecipeSteps;
import com.example.Recipe_Pal.Utils.Difficulty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

@Getter
@AllArgsConstructor
@Setter

public class RecipeResponseDto {

    private String name;
    private String description;
    private String region;
    private Difficulty difficulty;
    private String category;
    private Integer cookTime;
    private String createdBy;

    private List<Ingredient> ingredients=new ArrayList<>();
    private List<RecipeSteps> recipeSteps=new ArrayList<>();
}
