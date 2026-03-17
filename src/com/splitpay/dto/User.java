package com.splitpay.dto;

import java.util.Map;

public class User {
    private long id;
    private String name;
    private String email;
    private String passwordHash;

    public User(String name, String email, String passwordHash) {
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public long getId() { return id; }
    public void setId(long id) {
        this.id = id;
    }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
}
