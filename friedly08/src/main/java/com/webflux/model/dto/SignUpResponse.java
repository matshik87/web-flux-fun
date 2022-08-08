package com.webflux.model.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Value;

@Value
public class SignUpResponse {
    String userId;
    String token;
    String secret;

    @Builder
    @JsonCreator
    public SignUpResponse(
            @JsonProperty("userId") String userId,
            @JsonProperty("token") String token,
            @JsonProperty("secret") String secret
    ) {
        this.userId = userId;
        this.token = token;
        this.secret = secret;
    }
}
