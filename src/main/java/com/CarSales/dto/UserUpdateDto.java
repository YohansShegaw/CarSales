package com.CarSales.dto;

import com.CarSales.Enum.UserRole;
import lombok.Data;

import java.util.Set;

@Data
public class UserUpdateDto {
    private String firstName;
    private String lastName;
    private String email;
    private Set<UserRole> roles;
    private boolean enabled;
}