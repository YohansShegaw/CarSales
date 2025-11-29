package com.CarSales.dto;

import lombok.*;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Data
public class JwtAuthenticationResponse {
    private String accessToken;
    private String tokenType = "Bearer";
    private Long userId;
    private String email;
    private List<String> roles;

 public JwtAuthenticationResponse(String accessToken, Long userId, String email, List<String> roles) {
        this.accessToken = accessToken;
        this.userId = userId;
        this.email = email;
        this.roles = roles;
    }

}

