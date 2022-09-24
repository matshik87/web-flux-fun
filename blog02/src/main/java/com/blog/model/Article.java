package com.blog.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.io.Serializable;
import java.util.Date;

@Document(indexName = "blog02_article")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Article implements Serializable {
    @Id
    @Field(type = FieldType.Text)
    private String id;
    @Field(type = FieldType.Text)
    private String title;
    @Field(type = FieldType.Text)
    private String link;
    @Field(type = FieldType.Text)
    private String summary;
    @Field(type = FieldType.Text)
    private String body;
    @Field(type = FieldType.Nested)
    private User author;
    @Field(type = FieldType.Date)
    private Date createdDate = new Date();
}
