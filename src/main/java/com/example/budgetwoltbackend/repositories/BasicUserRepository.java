package com.example.budgetwoltbackend.repositories;

import com.example.budgetwoltbackend.models.BasicUser;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BasicUserRepository extends JpaRepository<BasicUser,Integer> {
}
