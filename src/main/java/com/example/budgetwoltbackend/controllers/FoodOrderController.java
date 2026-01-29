package com.example.budgetwoltbackend.controllers;


import com.example.budgetwoltbackend.dtos.MessageDTO;
import com.example.budgetwoltbackend.models.*;
import com.example.budgetwoltbackend.repositories.*;
import com.example.budgetwoltbackend.utils.LocalDateAdapter;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.stream.Collectors;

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
    @Autowired
    private RestaurantRepository restaurantRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private DriverRepository driverRepository;

    @GetMapping(value = "getMenuRestaurant/{id}")
    public Iterable<Cuisine> getRestaurantMenu(@PathVariable int id){
        return cuisineRepository.getCuisineByRestaurantId(id);
    }

    @GetMapping(value = "getOrderByUser/{id}")
    public @ResponseBody Iterable<FoodOrder> getOrdersForUser(@PathVariable int id) {
        return foodOrderRepository.getFoodOrdersByBuyer_Id(id);
    }

    @GetMapping(value = "getMessagesForOrder/{id}")
    public @ResponseBody Iterable<MessageDTO> getMessagesForOrder(@PathVariable int id) {
        Chat chat = chatRepository.getChatByFoodOrder_Id(id);
        if (chat == null) return new ArrayList<>();

        List<MessageDTO> uiMessages = new ArrayList<>();

        for (Review r : chat.getMessages()) {
            String name = "Unknown";
            if (r.getCommentOwner() != null) {
                name = r.getCommentOwner().getUsername();
            }
            uiMessages.add(new MessageDTO(name, r.getText()));
        }

        return uiMessages;
    }

    @PostMapping(value = "sendMessage")
    public @ResponseBody String sendMessage(@RequestBody String info) {
        Gson gson = new Gson();
        Properties properties = gson.fromJson(info, Properties.class);

        System.out.println(info);

        try {
            int userId = Integer.parseInt(properties.getProperty("userId"));
            int orderId = Integer.parseInt(properties.getProperty("orderId"));
            String text = properties.getProperty("messageText");

            BasicUser owner = basicUserRepository.findById(userId).orElse(null);
            FoodOrder order = foodOrderRepository.findById(orderId).orElse(null);

            if (owner != null && order != null && order.getChat() != null) {
                Review review = new Review(text, owner, order.getChat());
                reviewRepository.save(review);
                return "SUCCESS";
            }
            return "ERROR: User or Order not found";
        } catch (Exception e) {
            e.printStackTrace();
            return "ERROR: " + e.getMessage();
        }
    }

    @PostMapping(value = "createOrder")
    public @ResponseBody String createOrder(@RequestBody String info) {
        System.out.println("Received JSON: " + info);
        Gson gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .create();

        Properties properties = gson.fromJson(info, Properties.class);

        int buyerId = Integer.parseInt(properties.getProperty("userId"));
        int restaurantId = Integer.parseInt(properties.getProperty("restaurantId"));
        double totalPrice = Double.parseDouble(properties.getProperty("totalPrice"));

        Type listType = new TypeToken<List<Cuisine>>(){}.getType();
        List<Cuisine> receivedItems = gson.fromJson(properties.getProperty("items"), listType);

        BasicUser buyer = basicUserRepository.findById(buyerId).orElse(null);
        Restaurant restaurant = restaurantRepository.findById(restaurantId).orElse(null);

        List<Cuisine> finalItemsList = new ArrayList<>();
        for (Cuisine c : receivedItems) {
            Cuisine dbCuisine = cuisineRepository.findById(c.getId()).orElse(null);
            if (dbCuisine != null) {
                for (int i = 0; i < c.getQuantity(); i++) {
                    finalItemsList.add(dbCuisine);
                }
            }
        }

        FoodOrder order = new FoodOrder(
                "Order from " + restaurant.getName(),
                buyer,
                finalItemsList,
                totalPrice,
                OrderStatus.PENDING,
                restaurant
        );

        foodOrderRepository.save(order);
        return "SUCCESS";
    }

    @PostMapping(value = "/submitRating")
    public @ResponseBody String submitRating(@RequestBody String json) {
        try {
            JsonObject data = new GsonBuilder().create().fromJson(json, JsonObject.class);

            int authorId = data.get("authorId").getAsInt();
            int targetId = data.get("targetId").getAsInt();
            float rating = data.get("rating").getAsFloat();

            String content = data.has("content") ? data.get("content").getAsString() : "Rating: " + rating;

            BasicUser author = basicUserRepository.findById(authorId).orElse(null);
            BasicUser target = basicUserRepository.findById(targetId).orElse(null);

            if (author != null && target != null) {
                Review feedback = new Review();
                feedback.setCommentOwner(author);
                feedback.setFeedbackOwner(target);
                feedback.setText(content);

                reviewRepository.save(feedback);
                return "SUCCESS";
            }
            return "ERROR: Users not found";
        } catch (Exception e) {
            e.printStackTrace();
            return "ERROR";
        }
    }

    private void updateRestaurantAverage(Restaurant rest) {
        List<Review> reviews = reviewRepository.findAllByRestaurantId(rest.getId());
        double avg = reviews.stream().mapToDouble(Review::getRate).average().orElse(0.0);
        rest.setRating(avg);
        restaurantRepository.save(rest);
    }

    @GetMapping(value = "getWaitingOrders")
    public @ResponseBody Iterable<FoodOrder> getWaitingOrders() {
        return foodOrderRepository.findAll().stream()
                .filter(o -> o.getStatus() == OrderStatus.SEEN_BY_STAFF)
                .collect(Collectors.toList());
    }

    @PutMapping(value = "acceptOrder/{orderId}/{driverId}")
    public @ResponseBody String acceptOrder(@PathVariable int orderId, @PathVariable int driverId) {
        FoodOrder order = foodOrderRepository.findById(orderId).orElse(null);
        Driver driver = driverRepository.findById(driverId).orElse(null);

        if (order != null && driver != null) {
            order.setDriver(driver);
            order.setStatus(OrderStatus.IN_DELIVERY);

            foodOrderRepository.save(order);
            return "SUCCESS";
        }
        return "ERROR";
    }

    @PutMapping(value = "completeOrder/{orderId}")
    public @ResponseBody String completeOrder(@PathVariable int orderId) {
        FoodOrder order = foodOrderRepository.findById(orderId).orElse(null);
        if (order != null) {
            order.setStatus(OrderStatus.COMPLETED);
            foodOrderRepository.save(order);
            return "SUCCESS";
        }
        return "ERROR";
    }

    @GetMapping(value = "getDriverTasks/{driverId}")
    public @ResponseBody List<FoodOrder> getDriverTasks(@PathVariable int driverId) {
        List<FoodOrder> allOrders = (List<FoodOrder>) foodOrderRepository.findAll();
        List<FoodOrder> tasks = new ArrayList<>();

        for (FoodOrder o : allOrders) {

            if (o.getStatus() == OrderStatus.SEEN_BY_STAFF) {
                tasks.add(o);
            }
            else if (o.getStatus() == OrderStatus.IN_DELIVERY) {
                if (o.getDriver() != null && o.getDriver().getId() == driverId) {
                    tasks.add(o);
                }
            }
        }
        System.out.println("Returning " + tasks.size() + " tasks to Android.");
        return tasks;
    }

    @GetMapping(value = "getDriverHistory/{driverId}")
    public @ResponseBody List<FoodOrder> getDriverHistory(@PathVariable int driverId) {
        return foodOrderRepository.findAll().stream()
                .filter(o -> o.getDriver() != null
                        && o.getDriver().getId() == driverId
                        && o.getStatus() == OrderStatus.COMPLETED)
                .collect(Collectors.toList());
    }
}
