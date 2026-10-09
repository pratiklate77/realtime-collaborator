package com.pratik.realtime_collaborator.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "document_collaborators")
@CompoundIndex(name = "unique_document_user", def = "{'documentId': 1, 'userId': 1}", unique = true)
public class DocumentCollaborator {

    public enum Role {
        OWNER, EDITOR, VIEWER
    }

    @Id
    private String id;
    private String documentId;
    private String userId;
    private Role role;

    public DocumentCollaborator() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDocumentId() {
        return documentId;
    }

    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
