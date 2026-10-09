package com.pratik.realtime_collaborator.repository;

import com.pratik.realtime_collaborator.model.DocumentCollaborator;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface DocumentCollaboratorRepository extends MongoRepository<DocumentCollaborator, String> {

    List<DocumentCollaborator> findByUserId(String userId);

    Optional<DocumentCollaborator> findByDocumentIdAndUserId(String documentId, String userId);

}
