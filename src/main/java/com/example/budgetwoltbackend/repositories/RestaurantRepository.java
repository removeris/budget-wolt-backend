package com.example.budgetwoltbackend.repositories;

import com.example.budgetwoltbackend.models.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RestaurantRepository extends JpaRepository<Restaurant,Integer> {
}
