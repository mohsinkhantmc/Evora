package com.khan.practice.dto;

import com.khan.practice.model.User;
import com.khan.practice.model.UserRole;
import lombok.Getter;

@Getter
public class UserProfileDTO {
    private final String name;
    private final String email;
    private final UserRole role;
    private final String phone;

    public UserProfileDTO(User user) {
        this.name = user.getName();
        this.email = user.getEmail();
        this.role = user.getUserRole();
        this.phone = user.getPhone();
    }
}
