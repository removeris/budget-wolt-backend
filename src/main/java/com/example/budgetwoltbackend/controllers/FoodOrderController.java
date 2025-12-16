package com.example.budgetwoltbackend.controllers;


import com.example.budgetwoltbackend.models.*;
import com.example.budgetwoltbackend.repositories.*;
import com.google.gson.Gson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Properties;

@RestController
public class FoodOrderController {
    @Autowired
    FoodOrderRepository foodOrderRepository;
    @Autowired
    private ChatRepository chatRepository;
    @Autowired
    private BasicUserRepository basicUserRepository;
    @Autowired
    private ReviewRepository reviewRepository;
    @Autowired
    private CuisineRepository cuisineRepository;

    @GetMapping(value = "getMenuRestaurant/{id}")
    public Iterable<Cuisine> getRestaurantMenu(@PathVariable int id){
        return cuisineRepository.getCuisineByRestaurantId(id);
    }

    @GetMapping(value = "getOrderByUser/{id}")
    public @ResponseBody Iterable<FoodOrder> getOrdersForUser(@PathVariable int id) {
        return foodOrderRepository.getFoodOrdersByBuyer_Id(id);
    }

    @GetMapping(value = "getMessagesForOrder/{id}")
    public @ResponseBody Iterable<Review> getMessagesForOrder(@PathVariable int id) {
        Chat chat = chatRepository.getChatByFoodOrder_Id(id);
        if(chat == null){
            FoodOrder order = foodOrderRepository.getReferenceById(id);
            Chat chat1 = new Chat("User " + order.getBuyer().getUsername(), "Chat order" + id, order);
            order.setChat(chat1);
            chatRepository.save(chat1);
        }
        return chatRepository.getChatByFoodOrder_Id(id).getMessages();
    }

    @PostMapping(value = "sendMessage")
    public @ResponseBody String sendMessage(@RequestBody String info) {
        Gson gson = new Gson();
        Properties properties = gson.fromJson(info, Properties.class);
        var messageText = properties.getProperty("messageText");
        var commentOwner = basicUserRepository.getReferenceById(Integer.valueOf(properties.getProperty("userId")));
        var order = foodOrderRepository.getReferenceById(Integer.valueOf(properties.getProperty("orderId")));

        Review review = new Review(messageText, commentOwner, order.getChat());
        reviewRepository.save(review);

        return "test";

    }
}
