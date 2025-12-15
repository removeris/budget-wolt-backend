package com.example.budgetwoltbackend.repositories;

import com.example.budgetwoltbackend.models.Review;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewRepository extends JpaRepository<Review,Integer> {
}
