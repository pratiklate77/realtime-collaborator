package com.pratik.realtime_collaborator.service;


import com.pratik.realtime_collaborator.dto.EditDocumentRequest;
import com.pratik.realtime_collaborator.dto.UpdateDocumentRequest;
import com.pratik.realtime_collaborator.mapper.DocumentMapper;
import com.pratik.realtime_collaborator.model.CollaborativeDocument;
import com.pratik.realtime_collaborator.model.DocumentCollaborator;
import com.pratik.realtime_collaborator.model.User;
import com.pratik.realtime_collaborator.repository.DocumentCollaboratorRepository;
import com.pratik.realtime_collaborator.repository.DocumentRepository;
import com.pratik.realtime_collaborator.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final DocumentMapper documentMapper;
    private final UserRepository userRepository;
    private final DocumentCollaboratorRepository documentCollaboratorRepository;

    public DocumentService(DocumentRepository documentRepository, DocumentMapper documentMapper,
                           UserRepository userRepository, DocumentCollaboratorRepository documentCollaboratorRepository){
        this.documentRepository = documentRepository;
        this.documentMapper =  documentMapper;
        this.userRepository = userRepository;
        this.documentCollaboratorRepository = documentCollaboratorRepository;
    }

// Create document  at first time
    public CollaborativeDocument createDocument(String title, String ownerId){
        if(documentRepository.existsByTitle(title)){
            throw new IllegalArgumentException(
                    "A Document with the same name exists !!");
        }
        User owner = userRepository.findById(ownerId)
                .orElseThrow( ()->
                        new RuntimeException("User not found !!"));
        CollaborativeDocument collaborativeDocument = new CollaborativeDocument( );
        collaborativeDocument.setTitle(title);
        collaborativeDocument.setOwnerId(owner.getId());
        Instant now = Instant.now();
        collaborativeDocument.setCreatedAt(now);
        collaborativeDocument.setUpdatedAt(now);
        collaborativeDocument.setCurrentContent("");
        collaborativeDocument.setCurrentVersion(0);
        CollaborativeDocument savedDocument = documentRepository.save(collaborativeDocument);

        DocumentCollaborator ownerCollaborator = new DocumentCollaborator();
        ownerCollaborator.setDocumentId(savedDocument.getId());
        ownerCollaborator.setUserId(owner.getId());
        ownerCollaborator.setRole(DocumentCollaborator.Role.OWNER);
        documentCollaboratorRepository.save(ownerCollaborator);

        return savedDocument;
        }
// Update Document title

    public CollaborativeDocument updateTitle(String id, String title){
        CollaborativeDocument document = documentRepository.findById(id)
                .orElseThrow( ()->
                new RuntimeException("Document Not Found !!"));
        if (documentRepository.existsByTitleAndIdNot(title, id)){
            throw new RuntimeException("Document with this title already Exists !! ");
        }
        document.setTitle(title);
        document.setUpdatedAt(Instant.now());
        return documentRepository.save(document);
    }
// To edit the document

    public CollaborativeDocument editDocument(EditDocumentRequest document){

        String id = document.getId();
        CollaborativeDocument document1 = documentRepository.findById(id).orElseThrow(() ->
                new RuntimeException("Document Not found"));
        documentMapper.updateDocument(document1, document);
        document1.setUpdatedAt(Instant.now());


        return documentRepository.save(document1);
    }
// Find the document by title
    public CollaborativeDocument findDocumentByTitle(String title){
        System.out.println("Searching for title: [" + title + "]");
        return  documentRepository.findByTitle(title)
                .orElseThrow( ()->
                        new RuntimeException("Document not found"));
    }
// Find the document by ID
    public CollaborativeDocument findDocumentById(String id){
        System.out.println("Fetching Document with Id : " +id);
        return documentRepository.findById(id)
                .orElseThrow( () ->
                        new RuntimeException("Document Not Found  this is from DocumentService !! "));
    }

// Find the document by ID with ownership / collaboration authorization
    public CollaborativeDocument findDocumentById(String id, String userId){
        System.out.println("Fetching Document with Id : " +id);
        CollaborativeDocument document = documentRepository.findById(id)
                .orElseThrow( () ->
                        new RuntimeException("Document Not Found  this is from DocumentService !! "));
        boolean isOwner = userId != null && userId.equals(document.getOwnerId());
        boolean isCollaborator = userId != null &&
                documentCollaboratorRepository.findByDocumentIdAndUserId(id, userId).isPresent();
        if (!isOwner && !isCollaborator) {
            throw new RuntimeException("You do not have permission to access this document !!");
        }
        return document;
    }

// Find all documents owned by the user
    public List<CollaborativeDocument> getOwnedDocuments(String ownerId){
        return documentRepository.findByOwnerId(ownerId);
    }

// Find all documents shared with the user (via collaboration records)
    public List<CollaborativeDocument> getSharedDocuments(String userId){
        List<DocumentCollaborator> collaborations = documentCollaboratorRepository.findByUserId(userId);
        Map<String, CollaborativeDocument> documentsById = new LinkedHashMap<>();
        for (DocumentCollaborator collaboration : collaborations) {
            documentRepository.findById(collaboration.getDocumentId())
                    .ifPresent(document -> documentsById.putIfAbsent(document.getId(), document));
        }
        return new ArrayList<>(documentsById.values());
    }

// Find all documents available to the user (owned + shared), without duplicates
    public List<CollaborativeDocument> getAllDocuments(String userId){
        Map<String, CollaborativeDocument> documentsById = new LinkedHashMap<>();
        getOwnedDocuments(userId).forEach(document -> documentsById.put(document.getId(), document));
        getSharedDocuments(userId).forEach(document -> documentsById.putIfAbsent(document.getId(), document));
        return new ArrayList<>(documentsById.values());
    }






}
