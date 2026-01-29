package com.example.budgetwoltbackend.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class FoodOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String title;
    @ManyToOne
    private BasicUser buyer;
    @ManyToMany
    @JoinTable(
            name = "order_items",
            joinColumns = @JoinColumn(name = "order_id"),
            inverseJoinColumns = @JoinColumn(name = "cuisine_id")
    )
    private List<Cuisine> items;
    private double price;
    @OneToOne(cascade = CascadeType.ALL)
    private Chat chat;
    @Enumerated(EnumType.STRING)
    private OrderStatus status;
    @ManyToOne
    private Restaurant restaurant;
    @ManyToOne
    private Driver driver;
    private LocalDate dateCreated;
    private LocalDate dateUpdated;

    public FoodOrder(String title, BasicUser buyer, List<Cuisine> items, double price, OrderStatus status, Restaurant restaurant) {
        this.title = title;
        this.buyer = buyer;
        this.items = items;
        this.price = price;
        this.status = status;
        this.restaurant = restaurant;
        dateCreated = LocalDate.now();
        dateUpdated = LocalDate.now();
    }

    public String toString() {
        return "ID: " + id + " " + title + " " + price;
    }
}
