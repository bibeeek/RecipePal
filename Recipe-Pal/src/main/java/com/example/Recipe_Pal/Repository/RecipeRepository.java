package com.example.Recipe_Pal.Repository;

import com.example.Recipe_Pal.Entity.Ingredient;
import com.example.Recipe_Pal.Entity.Recipe;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RecipeRepository extends JpaRepository<Recipe, Long> {

    void deleteByName(String name);

    Optional<Recipe> findByName(String name);

    Boolean existsByName(String name);

    List<Recipe> findAllByUserId(Long userId, Pageable pageable);


}