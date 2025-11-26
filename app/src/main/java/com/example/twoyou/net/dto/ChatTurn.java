package com.example.twoyou.net.dto;

public class ChatTurn {
    public String role;    // "user" | "assistant" | "system"
    public String content;

    public ChatTurn() {}
    public ChatTurn(String role, String content) {
        this.role = role; this.content = content;
    }
}