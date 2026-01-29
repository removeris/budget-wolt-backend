package com.example.budgetwoltbackend.dtos;

public class MessageDTO {
    public String sender;
    public String text;

    public MessageDTO(String sender, String text) {
        this.sender = sender;
        this.text = text;
    }
}
