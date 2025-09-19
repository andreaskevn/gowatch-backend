package com.gowatch.dto;

import lombok.Data;
import lombok.AllArgsConstructor;

@Data
@AllArgsConstructor
public class UserResponse {
    private Long user_id;
    private String name;
    private String email;
    private String token;
}
