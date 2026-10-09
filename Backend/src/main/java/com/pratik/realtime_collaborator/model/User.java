package com.pratik.realtime_collaborator.model;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.Generated;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;
import org.springframework.data.mongodb.core.mapping.FieldType;
import org.springframework.data.mongodb.core.mapping.MongoId;

import java.lang.annotation.Target;
import java.lang.reflect.Method;
import java.time.Instant;
import java.util.List;

@Getter
@Setter
@Document(collection = "users")
public class User {

    @MongoId(targetType = FieldType.IMPLICIT)
    private String id;
    private  String userName;
    private  String email;
    private String password;
    private Instant createdAt;
    private Instant updatedAt;

    private List<CollaborativeDocument> documents;

    @PostConstruct
    private void create(){
        setCreatedAt(Instant.now());
        setUpdatedAt(Instant.now());
    }




}




