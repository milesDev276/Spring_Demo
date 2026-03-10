package main.java.com.example.demo.event;

public class RegisterEvent {
    private Long userId;
    private String email;
    private String name;
    public RegisterEvent(Long userId, String email, String name) {
        this.userId = userId;
        this.email = email;
        this.name = name;
    }
    
}

