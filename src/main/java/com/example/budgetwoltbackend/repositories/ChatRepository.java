package com.example.budgetwoltbackend.repositories;

import com.example.budgetwoltbackend.models.Chat;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatRepository extends JpaRepository<Chat,Integer> {
    Chat getChatByFoodOrder_Id(int id);
}
