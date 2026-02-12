package com.example.Recipe_Pal.Services;


import com.example.Recipe_Pal.Dtos.RecipeRequestDto;
import com.example.Recipe_Pal.Dtos.RecipeResponseDto;
import com.example.Recipe_Pal.Entity.Recipe;
import com.example.Recipe_Pal.Entity.User;
import com.example.Recipe_Pal.Exceptions.BadRequestException;
import com.example.Recipe_Pal.Exceptions.ResourceNotFoundException;
import com.example.Recipe_Pal.Repository.RecipeRepository;
import com.example.Recipe_Pal.Repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RecipeServices {

    private final RecipeRepository recipeRepository;
    private final UserRepository userRepository;


    //only for logged in user or admin
    public Recipe addNewRecipe(RecipeRequestDto requestDto) {


        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
       User user= (User) authentication.getPrincipal();


        User dbuser = userRepository.findByUserName(user.getUserName()).orElseThrow(() -> new ResourceNotFoundException("User Not Found"));

        if (recipeRepository.existsByName(requestDto.getName())){
            throw  new ResourceNotFoundException("Recipe Already Exists");
        }
        if (requestDto.getCookTime()<=0){
            throw new BadRequestException("Invalid CookTime");
        }

        Recipe recipe1 = Recipe.builder()
                .name(requestDto.getName())
                .userId(dbuser.getId())
                .Category(requestDto.getCategory())
                .difficulty(requestDto.getDifficulty())
                .region(requestDto.getRegion())
                .cookTime(requestDto.getCookTime())
                .createdAt(LocalDateTime.now())
                .description(requestDto.getDescription())
                .createdBy(dbuser.getUserName())
                .build();
      return  recipeRepository.save(recipe1);



    }

    public List<RecipeResponseDto> getAllRecipeOfUser(){


        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user= (User) authentication.getPrincipal();

        List<Recipe> recipe = recipeRepository.findAllByUserId(user.getId(),Pageable.ofSize(100));
        if (recipe.isEmpty()){
            throw new ResourceNotFoundException("No recipe for this user");
        }
        return recipe.stream().map(response->new RecipeResponseDto(
                response.getName(),
                response.getDescription(),
                response.getRegion(),
                response.getDifficulty(),
                response.getCategory(),
                response.getCookTime(),
                response.getCreatedBy(),
                response.getIngredients(),
                response.getRecipeSteps()

        )).toList();

    }

    //public endpoint
    public List<RecipeResponseDto> getAllRecipe(int page,int size) {

        Pageable pageable= PageRequest.of(page,size);
        Page<Recipe> recipePage =  recipeRepository.findAll(pageable);

        List<Recipe> recipes=recipePage.getContent();

        //ig mapping all of them to a list
        return recipes.stream().map(response -> new RecipeResponseDto(
                response.getName(),
                response.getDescription(),
                response.getRegion(),
                response.getDifficulty(),
                response.getCategory(),
                response.getCookTime(),
                response.getCreatedBy(),
                response.getIngredients(),
                response.getRecipeSteps()

        )).toList();
    }

    //for admin Only
    @Transactional
    public void deleteRecipeByName(String name) {
        recipeRepository.findByName(name).orElseThrow(()->new ResourceNotFoundException("Recipe Not Found"));
        recipeRepository.deleteByName(name);
    }

    @Transactional
    public void deleteRecipeByNameForThatUser(String name){

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User authenticatedUser = (User) authentication.getPrincipal();
        String username = authenticatedUser.getUserName();



        User user=userRepository.findByUserName(username).orElseThrow(()->new ResourceNotFoundException("User Not found"));

        Recipe recipe = recipeRepository.findByName(name).orElseThrow(() -> new ResourceNotFoundException("Recipe Not Found"));
        if (user.getId().equals(recipe.getUserId())){

            recipeRepository.deleteByName(name);
        }
        else {
            throw new ResourceNotFoundException("This Recipe Doesn't Exists for this User");
        }


    }


    //for the one who made the recipe
    public Recipe updateRecipe(Recipe updatedRecipe, String name) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user= (User) authentication.getPrincipal();




        Recipe existingRecipe = recipeRepository.findByName(name).orElseThrow(() -> new ResourceNotFoundException("No Recipe Found"));

        if (!existingRecipe.getUserId().equals(user.getId())){
            throw new ResourceNotFoundException("This Recipe Doesn't exist For this user");
        }

        if (updatedRecipe.getName() != null && !updatedRecipe.getName().isEmpty()) {
            existingRecipe.setName(updatedRecipe.getName());
        }
        if (updatedRecipe.getCategory() != null && !updatedRecipe.getCategory().isEmpty()) {
            existingRecipe.setCategory(updatedRecipe.getCategory());
        }
        if (updatedRecipe.getDifficulty() != null) {
            existingRecipe.setDifficulty(updatedRecipe.getDifficulty());
        }
        if (updatedRecipe.getRegion() != null && !updatedRecipe.getRegion().isEmpty()) {
            existingRecipe.setRegion(updatedRecipe.getRegion());
        }
        if (updatedRecipe.getDescription() != null && !updatedRecipe.getDescription().isEmpty()) {
            existingRecipe.setDescription(updatedRecipe.getDescription());
        }
        if (updatedRecipe.getCreatedBy() != null && !updatedRecipe.getCreatedBy().isEmpty()) {
            existingRecipe.setCreatedBy(updatedRecipe.getCreatedBy());
        }
        if (updatedRecipe.getCookTime() != null) {
            existingRecipe.setCookTime(updatedRecipe.getCookTime());
        }


        return recipeRepository.save(existingRecipe);
    }



}
