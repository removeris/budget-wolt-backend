package com.example.budgetwoltbackend.repositories;

import com.example.budgetwoltbackend.models.Cuisine;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CuisineRepository extends JpaRepository<Cuisine,Integer> {
    Iterable<Cuisine> getCuisineByRestaurantId(int id);
}
