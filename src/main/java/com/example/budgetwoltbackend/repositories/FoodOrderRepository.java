package com.example.budgetwoltbackend.repositories;

import com.example.budgetwoltbackend.models.FoodOrder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FoodOrderRepository extends JpaRepository<FoodOrder,Integer> {
    Iterable<FoodOrder> getFoodOrdersByBuyer_Id(int id);
}
