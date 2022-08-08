package com.webflux.tobedeleted;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Value;

@Value
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PostModel {
    Integer userId;
    Integer id;
    String title;
    String body;

    public PostModel(
            @JsonProperty("userId") Integer userId,
            @JsonProperty("id") Integer id,
            @JsonProperty("title") String title,
            @JsonProperty("body") String body
    ) {
        this.userId = userId;
        this.id = id;
        this.title = title;
        this.body = body;
    }
}
