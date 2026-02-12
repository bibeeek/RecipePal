package com.example.Recipe_Pal.Services;

import com.example.Recipe_Pal.Entity.Ingredient;
import com.example.Recipe_Pal.Entity.Recipe;
import com.example.Recipe_Pal.Entity.RecipeSteps;
import com.example.Recipe_Pal.Exceptions.ResourceNotFoundException;
import com.example.Recipe_Pal.Repository.RecipeRepository;
import com.example.Recipe_Pal.Repository.RecipeStepsRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RecipeStepServices {

    @Autowired
    private RecipeRepository recipeRepository;

    @Autowired
    private RecipeStepsRepository recipeStepsRepository;

    public void addSingleRecipeStep(Long recipeId, RecipeSteps recipeSteps){

        Recipe recipe = recipeRepository.findById(recipeId).orElseThrow(() -> new ResourceNotFoundException("Recipe not Found"));
        validateSteps(recipeSteps);
        if (recipeStepsRepository.existsByRecipeAndStepNumber(recipe,recipeSteps.getStepNumber())){
            throw new ResourceNotFoundException("this step already exist with stepNo "+recipeSteps.getRecipeStepId());
        }

        RecipeSteps recipeSteps1=RecipeSteps.builder()
                .instruction(recipeSteps.getInstruction())
                .stepNumber(recipeSteps.getStepNumber())
                .recipe(recipe)
                .build();


        recipe.getRecipeSteps().add(recipeSteps1);

        recipeRepository.save(recipe);
    }

    public void addBatchRecipeSteps(Long recipeId, List<RecipeSteps> recipeSteps){
        Recipe recipe = recipeRepository.findById(recipeId).orElseThrow(() -> new ResourceNotFoundException("Recipe not Found"));

        for (RecipeSteps r:recipeSteps){
            validateSteps(r);
            if (recipeStepsRepository.existsByRecipeAndStepNumber(recipe,r.getStepNumber())){
                throw new ResourceNotFoundException("this step already exist with stepNo"+r.getRecipeStepId());
            }
            RecipeSteps recipe1 = RecipeSteps.builder()
                    .stepNumber(r.getStepNumber())
                    .instruction(r.getInstruction())

                    .recipe(recipe)
                    .build();

            recipe.getRecipeSteps().add(recipe1);
        }
        recipeRepository.save(recipe);

    }

    public RecipeSteps updateRecipeStep(Long recipeStepId,RecipeSteps upRecipeStep){

        RecipeSteps recipeSteps = recipeStepsRepository.findById(recipeStepId).orElseThrow(() -> new ResourceNotFoundException("Not found for this id"));

        validateSteps(recipeSteps);

        if (!upRecipeStep.getInstruction().isEmpty() && !upRecipeStep.getInstruction().isBlank()){
            recipeSteps.setInstruction(upRecipeStep.getInstruction());
        }
        if (upRecipeStep.getStepNumber()!=null &&upRecipeStep.getStepNumber()>0){
            recipeSteps.setStepNumber(upRecipeStep.getStepNumber());
        }

        return recipeStepsRepository.save(recipeSteps);


    }
    public void deleteRecipeStepById(Long recipeStepId){

        recipeStepsRepository.findById(recipeStepId).orElseThrow(() -> new RuntimeException("Not found for this id"));

        recipeStepsRepository.deleteById(recipeStepId);
    }

    @Transactional
    public void deleteAllById(Long recipeId){
        Recipe recipe = recipeRepository.findById(recipeId).orElseThrow(() -> new ResourceNotFoundException("Recipe not Found"));
        recipe.getRecipeSteps().clear();
    }


    private void validateSteps(RecipeSteps recipeSteps) {

        if (recipeSteps.getStepNumber()<=0){
            throw new ResourceNotFoundException("RecipeSteps Cant be 0");
        }
        if (recipeSteps.getInstruction().isEmpty() ||recipeSteps.getInstruction().isBlank()){
            throw new ResourceNotFoundException("No Instruction Given");
        }
    }

}
