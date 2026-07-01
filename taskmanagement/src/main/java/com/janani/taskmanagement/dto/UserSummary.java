package com.janani.taskmanagement.dto;

import com.janani.taskmanagement.entity.User;

public class UserSummary {

    private Long id;
    private String name;
    private String email;
    private String role;

    public UserSummary() {
    }

    public static UserSummary from(User user) {
        UserSummary dto = new UserSummary();
        dto.id = user.getId();
        dto.name = user.getName();
        dto.email = user.getEmail();
        dto.role = user.getRole().name();
        return dto;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getRole() { return role; }

    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setRole(String role) { this.role = role; }
}
