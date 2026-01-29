package com.example.budgetwoltbackend.repositories;

import com.example.budgetwoltbackend.models.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review,Integer> {
    List<Review> findAllByRestaurantId(int id);
}
