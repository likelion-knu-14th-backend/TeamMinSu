package com.example.teamminsu.auth.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class GoogleTokenResponseDto {
    private String access_token;
    private String token_type;
    private Integer expires_in;
    private String scope;
}