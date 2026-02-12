package com.example.Recipe_Pal.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;


@Entity
@Getter
@Setter
@AllArgsConstructor
@RequiredArgsConstructor
@Builder
public class RecipeSteps {

    @Id
    @JsonIgnore
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long recipeStepId;

    @Column(nullable = false,unique = false)
    private Integer stepNumber;

    @Column(nullable = false,unique = false)
    private String instruction;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "recipeId")
    private Recipe recipe;


}
