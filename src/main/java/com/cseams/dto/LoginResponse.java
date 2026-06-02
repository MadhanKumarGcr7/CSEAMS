package com.cseams.dto;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LoginResponse {
    private String token;
    private String username;
    private String email;
    private String role;
    private Long id; // userId or profileId
}
