package com.pratik.realtime_collaborator;

import com.pratik.realtime_collaborator.dto.CreateUser;
import com.pratik.realtime_collaborator.model.CollaborativeDocument;
import com.pratik.realtime_collaborator.model.DocumentCollaborator;
import com.pratik.realtime_collaborator.model.User;
import com.pratik.realtime_collaborator.repository.DocumentCollaboratorRepository;
import com.pratik.realtime_collaborator.repository.DocumentRepository;
import com.pratik.realtime_collaborator.repository.UserRepository;
import com.pratik.realtime_collaborator.service.AuthService;
import com.pratik.realtime_collaborator.service.DocumentService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DuplicateKeyException;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class DocumentCollaborationTests {

    @Autowired
    private DocumentService documentService;

    @Autowired
    private AuthService authService;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private DocumentCollaboratorRepository documentCollaboratorRepository;

    @Autowired
    private UserRepository userRepository;

    private final List<String> createdUserIds = new ArrayList<>();
    private final List<String> createdDocumentIds = new ArrayList<>();
    private String uniqueSuffix;

    @BeforeEach
    void setUp() {
        uniqueSuffix = UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    }

    @AfterEach
    void tearDown() {
        documentCollaboratorRepository.deleteAll();
        createdDocumentIds.forEach(id -> documentRepository.deleteById(id));
        createdUserIds.forEach(id -> userRepository.deleteById(id));
        createdUserIds.clear();
        createdDocumentIds.clear();
    }

    private User createUser(String name) {
        User user = authService.saveUser(new CreateUser(name, name + "@" + uniqueSuffix + ".test", "password123"));
        createdUserIds.add(user.getId());
        return user;
    }

    private CollaborativeDocument createDocument(User owner, String title) {
        CollaborativeDocument document = documentService.createDocument(title, owner.getId());
        createdDocumentIds.add(document.getId());
        return document;
    }

    private DocumentCollaborator shareDocument(String documentId, String userId, DocumentCollaborator.Role role) {
        DocumentCollaborator collaborator = new DocumentCollaborator();
        collaborator.setDocumentId(documentId);
        collaborator.setUserId(userId);
        collaborator.setRole(role);
        return documentCollaboratorRepository.save(collaborator);
    }

    @Test
    void userCanRetrieveOwnedDocuments() {
        User owner = createUser("owner");
        CollaborativeDocument first = createDocument(owner, "Owned Doc " + uniqueSuffix);
        CollaborativeDocument second = createDocument(owner, "Owned Doc 2 " + uniqueSuffix);
        User other = createUser("other");
        createDocument(other, "Other Doc " + uniqueSuffix);

        List<CollaborativeDocument> owned = documentService.getOwnedDocuments(owner.getId());

        assertEquals(2, owned.size());
        assertTrue(owned.stream().allMatch(document -> owner.getId().equals(document.getOwnerId())));
        Set<String> ownedIds = owned.stream().map(CollaborativeDocument::getId).collect(Collectors.toSet());
        assertTrue(ownedIds.contains(first.getId()));
        assertTrue(ownedIds.contains(second.getId()));
        assertFalse(ownedIds.contains(other.getId()));
        assertFalse(owned.stream().anyMatch(document -> ("Other Doc " + uniqueSuffix).equals(document.getTitle())));
    }

    @Test
    void userCanRetrieveSharedDocuments() {
        User owner = createUser("owner");
        CollaborativeDocument document = createDocument(owner, "Shared Doc " + uniqueSuffix);
        User collaborator = createUser("collaborator");

        shareDocument(document.getId(), collaborator.getId(), DocumentCollaborator.Role.EDITOR);

        List<CollaborativeDocument> shared = documentService.getSharedDocuments(collaborator.getId());

        assertEquals(1, shared.size());
        assertEquals(document.getId(), shared.get(0).getId());
    }

    @Test
    void sharedDocumentsHandlesEmptyCollaborationList() {
        User user = createUser("noshared");

        assertTrue(documentService.getSharedDocuments(user.getId()).isEmpty());
    }

    @Test
    void sharedDocumentsIgnoresCollaborationsForDeletedDocuments() {
        User owner = createUser("owner");
        CollaborativeDocument document = createDocument(owner, "To Be Deleted " + uniqueSuffix);
        User user = createUser("user");

        shareDocument(document.getId(), user.getId(), DocumentCollaborator.Role.VIEWER);
        documentRepository.deleteById(document.getId());

        assertTrue(documentService.getSharedDocuments(user.getId()).isEmpty());
    }

    @Test
    void allDocumentsCombinesOwnedAndSharedWithoutDuplicates() {
        User owner = createUser("owner");
        CollaborativeDocument ownedDoc = createDocument(owner, "My Doc " + uniqueSuffix);
        User collaborator = createUser("collaborator");
        CollaborativeDocument sharedDoc = createDocument(collaborator, "Shared To Me " + uniqueSuffix);
        shareDocument(sharedDoc.getId(), owner.getId(), DocumentCollaborator.Role.VIEWER);

        List<CollaborativeDocument> all = documentService.getAllDocuments(owner.getId());

        assertEquals(2, all.size());
        Set<String> ids = all.stream().map(CollaborativeDocument::getId).collect(Collectors.toSet());
        assertTrue(ids.contains(ownedDoc.getId()));
        assertTrue(ids.contains(sharedDoc.getId()));
    }

    @Test
    void allDocumentsDeduplicatesByDocumentId() {
        User owner = createUser("owner");
        CollaborativeDocument document = createDocument(owner, "Dedup Doc " + uniqueSuffix);

        // The OWNER collaboration record created at document creation makes the
        // document appear in both owned and shared result sets; it must be returned once.
        List<CollaborativeDocument> all = documentService.getAllDocuments(owner.getId());

        assertEquals(1, all.size());
        assertEquals(document.getId(), all.get(0).getId());
    }

    @Test
    void userWithNoDocumentsReceivesEmptyList() {
        User user = createUser("lonely");

        assertTrue(documentService.getOwnedDocuments(user.getId()).isEmpty());
        assertTrue(documentService.getSharedDocuments(user.getId()).isEmpty());
        assertTrue(documentService.getAllDocuments(user.getId()).isEmpty());
    }

    @Test
    void userCannotRetrieveAnotherUsersPrivateDocuments() {
        User owner = createUser("owner");
        createDocument(owner, "Secret Doc " + uniqueSuffix);
        User stranger = createUser("stranger");

        List<CollaborativeDocument> strangerDocuments = documentService.getAllDocuments(stranger.getId());

        assertTrue(strangerDocuments.stream()
                .noneMatch(document -> ("Secret Doc " + uniqueSuffix).equals(document.getTitle())));
        assertTrue(documentService.getOwnedDocuments(stranger.getId()).stream()
                .noneMatch(document -> ("Secret Doc " + uniqueSuffix).equals(document.getTitle())));
    }

    @Test
    void findDocumentByIdAuthorizesOwnerAndCollaboratorAndRejectsOthers() {
        User owner = createUser("owner");
        CollaborativeDocument document = createDocument(owner, "Private Doc " + uniqueSuffix);
        User editor = createUser("editor");
        shareDocument(document.getId(), editor.getId(), DocumentCollaborator.Role.EDITOR);
        User stranger = createUser("stranger");

        assertEquals(document.getId(), documentService.findDocumentById(document.getId(), owner.getId()).getId());
        assertEquals(document.getId(), documentService.findDocumentById(document.getId(), editor.getId()).getId());
        assertThrows(RuntimeException.class,
                () -> documentService.findDocumentById(document.getId(), stranger.getId()));
    }

    @Test
    void createDocumentSetsOwnerFromServerAndCreatesOwnerCollaboration() {
        User owner = createUser("owner");
        CollaborativeDocument document = createDocument(owner, "Owned Correctly " + uniqueSuffix);

        assertEquals(owner.getId(), document.getOwnerId());

        List<DocumentCollaborator> ownerRecords = documentCollaboratorRepository.findByUserId(owner.getId());
        assertEquals(1, ownerRecords.size());
        assertEquals(DocumentCollaborator.Role.OWNER, ownerRecords.get(0).getRole());
        assertEquals(document.getId(), ownerRecords.get(0).getDocumentId());
        assertEquals(owner.getId(), ownerRecords.get(0).getUserId());
    }

    @Test
    void createDocumentRejectsUnknownOwner() {
        assertThrows(RuntimeException.class,
                () -> documentService.createDocument("Bogus Owner Doc " + uniqueSuffix, "nonexistent-user-id"));
    }

    @Test
    void duplicateCollaborationRecordsForSameDocumentAndUserAreRejected() {
        User owner = createUser("owner");
        CollaborativeDocument document = createDocument(owner, "Dup Collab " + uniqueSuffix);
        User collaborator = createUser("collaborator");
        shareDocument(document.getId(), collaborator.getId(), DocumentCollaborator.Role.EDITOR);

        DocumentCollaborator duplicate = new DocumentCollaborator();
        duplicate.setDocumentId(document.getId());
        duplicate.setUserId(collaborator.getId());
        duplicate.setRole(DocumentCollaborator.Role.VIEWER);

        assertThrows(DuplicateKeyException.class, () -> documentCollaboratorRepository.save(duplicate));
    }

}
