package com.shubho.ecommerce.security.payload;

import lombok.Data;

import java.util.List;

@Data
public class UserInfoResponse {
    private Long userId;
    private String username;
    private String jwtToken;
    private List<String> roles;

    public UserInfoResponse(Long userId, String username, List<String> roles, String jwtToken) {
        this.userId = userId;
        this.username = username;
        this.jwtToken = jwtToken;
        this.roles = roles;
    }

    public UserInfoResponse(Long userId, String username, List<String> roles) {
        this.userId = userId;
        this.username = username;
        this.roles = roles;
    }
}
