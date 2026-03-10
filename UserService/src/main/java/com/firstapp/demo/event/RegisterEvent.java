package com.firstapp.demo.event;

import java.io.Serializable;

public class RegisterEvent implements Serializable {
    private Long userId;
    private String email;
    private String name;
    public RegisterEvent(Long userId, String email, String name) {
        this.userId = userId;
        this.email = email;
        this.name = name;
    }
}
