package com.example.teamminsu.auth.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class GoogleUserInfoResponseDto {
    private String id;
    private String email;
    private String name;
}