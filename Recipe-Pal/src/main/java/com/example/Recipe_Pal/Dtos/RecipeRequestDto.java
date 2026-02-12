package com.example.Recipe_Pal.Dtos;

import com.example.Recipe_Pal.Utils.Difficulty;
import lombok.Getter;
import lombok.Setter;


import java.sql.Time;

@Getter
@Setter
public class RecipeRequestDto {

    private String name;

    private String description;

    private String region;

    private Difficulty difficulty;

    private String category;

    private Integer cookTime;

}
