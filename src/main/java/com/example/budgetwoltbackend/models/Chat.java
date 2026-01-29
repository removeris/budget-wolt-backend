package com.example.budgetwoltbackend.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Chat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String name;
    private String chatText;
    private LocalDate dateCreated;
    @OneToMany(mappedBy = "chat", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Review> messages;
    @OneToOne (mappedBy = "chat", cascade = CascadeType.ALL)
    @JsonIgnore
    private FoodOrder foodOrder;

    public Chat(String name, FoodOrder foodOrder) {
        this.name = name;
        this.dateCreated = LocalDate.now();
        this.messages = new ArrayList<>();

        this.foodOrder = foodOrder;
        if (foodOrder != null) {
            foodOrder.setChat(this);
        }
    }

    public Chat(String name, String chatText, FoodOrder foodOrder) {
        this.name = name;
        this.chatText = chatText;
        this.dateCreated = LocalDate.now();
        this.foodOrder = foodOrder;
    }
}
