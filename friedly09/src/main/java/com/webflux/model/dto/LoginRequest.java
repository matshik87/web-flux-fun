package com.webflux.model.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class LoginRequest {
    String email;
    String password;
    String code;

    @JsonCreator
    public LoginRequest(
            @JsonProperty("email") String email,
            @JsonProperty("password") String password,
            @JsonProperty("code") String code
    ) {
        this.email = email;
        this.password = password;
        this.code = code;
    }
}
