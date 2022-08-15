package com.webflux.model.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class MFASignupResponse {
    String userId;
    String secretKey;

    @JsonCreator
    public MFASignupResponse(
            @JsonProperty("userId") String userId,
            @JsonProperty("secretKey") String secretKey
    ) {
        this.userId = userId;
        this.secretKey = secretKey;
    }
}
