package org.reflux.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.MongoCredential;
import com.mongodb.reactivestreams.client.MongoClient;
import com.mongodb.reactivestreams.client.MongoClients;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.AbstractReactiveMongoConfiguration;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

@EnableMongoRepositories
@Configuration
public class MongoDBConfiguration /*extends AbstractReactiveMongoConfiguration */{
    /*@Autowired
    MongoDbProperties mongoDbProperties;

    @Override
    public com.mongodb.reactivestreams.client.MongoClient reactiveMongoClient() {
        MongoCredential credential = MongoCredential.createCredential(mongoDbProperties.getUsername(), mongoDbProperties.getDatabase(), mongoDbProperties.getPassword());
        MongoClientSettings clientSettings = MongoClientSettings.builder()
                .credential(credential)
                .applyConnectionString(new ConnectionString(mongoDbProperties.getConnectionString()))
                .build();
        MongoClient mongoClient = MongoClients.create(clientSettings);
        mongoClient.
        return mongoClient;
    }

    @Override
    protected String getDatabaseName() {
        return mongoDbProperties.getDatabase();
    }

    @Bean
    ObjectMapper objectMapper() {
        return Jackson2ObjectMapperBuilder.json().build();
    }*/
}
