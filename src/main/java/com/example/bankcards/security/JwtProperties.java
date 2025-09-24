package com.example.bankcards.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app.jwt")
@Getter
@Setter
public class JwtProperties {

    /** Secret key in Base64 format. */
    private String secretKey;

    /** Expiration time in milliseconds. */
    private long expiration;
}
