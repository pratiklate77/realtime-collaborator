package com.pratik.realtime_collaborator.repository;

import com.pratik.realtime_collaborator.model.CollaborativeDocument;
import com.pratik.realtime_collaborator.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface DocumentRepository extends MongoRepository<CollaborativeDocument, String> {

    List<CollaborativeDocument> findByOwnerId(String ownerId);

    boolean existsByTitle(String title);

    Optional<CollaborativeDocument> findByTitle(String title);

    boolean existsByTitleAndIdNot(String title, String id);

}




