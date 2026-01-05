package com.example.smartquizapp.models;

public class User {
    private final String username;
    private final String email;
    private final String password;
    private final String nickname;

    public User(String username, String email, String password, String nickname) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.nickname = nickname;
    }

    public String getUsername() { return username; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getNickname() { return nickname; }
}