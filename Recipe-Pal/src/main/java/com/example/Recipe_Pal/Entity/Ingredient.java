package com.example.Recipe_Pal.Entity;


import com.example.Recipe_Pal.Utils.Unit;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;



@Entity
@Getter
@Setter
@AllArgsConstructor
@RequiredArgsConstructor
@Builder
public class Ingredient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @JsonIgnore
    private long ingredientId;

    private String name;

    private Double quantity;

    @Enumerated(EnumType.STRING)
    private Unit unit;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "recipe_id")
    private Recipe recipe;


}
