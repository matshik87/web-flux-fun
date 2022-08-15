package com.webflux.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Value;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Value
@Document("mfa_users")
public class MFAUser {
    @Id
    String userId;
    String email;
    String hash;
    String salt;
    String secretKey;

    @Builder
    @JsonCreator
    public MFAUser(
            @JsonProperty("userId") String userId,
            @JsonProperty("email") String email,
            @JsonProperty("hash") String hash,
            @JsonProperty("salt") String salt,
            @JsonProperty("secretKey") String secretKey
    ) {
        this.userId = userId;
        this.email = email;
        this.hash = hash;
        this.salt = salt;
        this.secretKey = secretKey;
    }
}
