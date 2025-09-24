package com.example.bankcards.dto;


import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Builder
public class JwtRequest {

    private String username;
    private String password;
}
