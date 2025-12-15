package com.example.budgetwoltbackend.repositories;

import com.example.budgetwoltbackend.models.Driver;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DriverRepository extends JpaRepository<Driver,Integer> {
}
