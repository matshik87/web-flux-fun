package com.webflux.model.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class LoginResponse {
    String userId;
    String token;

    @JsonCreator
    public LoginResponse(
            @JsonProperty("userId") String userId,
            @JsonProperty("token") String token
    ) {
        this.userId = userId;
        this.token = token;
    }
}
