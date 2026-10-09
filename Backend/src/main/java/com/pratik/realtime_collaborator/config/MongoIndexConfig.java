package com.pratik.realtime_collaborator.config;

import com.pratik.realtime_collaborator.model.DocumentCollaborator;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.index.IndexOperations;

@Configuration
public class MongoIndexConfig {

    private final MongoTemplate mongoTemplate;

    public MongoIndexConfig(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @PostConstruct
    public void ensureIndexes() {
        IndexOperations indexOperations = mongoTemplate.indexOps(DocumentCollaborator.class);
        indexOperations.ensureIndex(new Index()
                .on("documentId", Sort.Direction.ASC)
                .on("userId", Sort.Direction.ASC)
                .unique()
                .named("unique_document_user"));
    }
}
