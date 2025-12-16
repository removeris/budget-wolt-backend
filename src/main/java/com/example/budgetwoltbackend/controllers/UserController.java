package com.example.budgetwoltbackend.controllers;

import com.example.budgetwoltbackend.models.Restaurant;
import com.example.budgetwoltbackend.models.User;
import com.example.budgetwoltbackend.repositories.DriverRepository;
import com.example.budgetwoltbackend.repositories.RestaurantRepository;
import com.example.budgetwoltbackend.repositories.UserRepository;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Properties;

@RestController
public class UserController {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private DriverRepository driverRepository;
    @Autowired
    private RestaurantRepository restaurantRepository;

    @GetMapping(value = "/allUsers")
    public @ResponseBody Iterable<User> getAllUsers() {
        return userRepository.findAll();
    }

    @GetMapping(value = "/allRestaurants")
    public @ResponseBody Iterable<Restaurant> getAllRestaurants() {
        return restaurantRepository.findAll();
    }

    @PostMapping(value = "/validateLogin")
    public @ResponseBody String getUserByCredentials(@RequestBody String info) {
        Gson gson = new Gson();
        Properties properties = gson.fromJson(info, Properties.class);
        String username = properties.getProperty("username");
        String password = properties.getProperty("password");

        User user = userRepository.getUserByUsername(username);

        if (user != null && BCrypt.checkpw(password, user.getPassword())) {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("userType", user.getClass().getName());
            jsonObject.addProperty("username", user.getUsername());
            jsonObject.addProperty("password", user.getPassword());
            jsonObject.addProperty("name", user.getName());
            jsonObject.addProperty("surname", user.getSurname());
            jsonObject.addProperty("id", user.getId());

            String json = gson.toJson(jsonObject);

            return json;
        }

        return null;
    }

    @PutMapping(value = "/updateUser")
    public @ResponseBody User updateUser(@RequestBody User user) {
        userRepository.save(user);
        return userRepository.getReferenceById(user.getId());
    }

    @PutMapping(value = "updateUserById/{id}")
    public @ResponseBody User updateUserById(@RequestBody String info, @PathVariable int id) {

        User user = userRepository.findById(id).orElseThrow(RuntimeException::new);

        Gson gson = new Gson();
        Properties properties = gson.fromJson(info, Properties.class);
        var name = properties.getProperty("name");
        user.setName(name);

        userRepository.save(user);
        return userRepository.getReferenceById(user.getId());
    }

    @PostMapping(value = "insertUser")
    public @ResponseBody User createUser(@RequestBody User user) {
        userRepository.save(user);
        return null;
        //return userRepository.getUserByLoginAndPassword(user.getLogin(), user.getPassword());
    }
}
