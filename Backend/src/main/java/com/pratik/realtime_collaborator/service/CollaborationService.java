package com.pratik.realtime_collaborator.service;

import com.pratik.realtime_collaborator.dto.EditDocumentRequest;
import com.pratik.realtime_collaborator.model.CollaborativeDocument;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.WebSocketSession;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CollaborationService {
    private final DocumentService documentService;
    private final Map<String, Set<WebSocketSession>> rooms = new ConcurrentHashMap<>();
    private final Set<WebSocketSession> roomSessions = ConcurrentHashMap.newKeySet();

    public CollaborationService(DocumentService documentService) {
        this.documentService = documentService;
    }

    public CollaborativeDocument getDocument(String id) {
        return documentService.findDocumentById(id);
    }


// Edit the document then publish to everyone in the room
    public CollaborativeDocument editDocument(EditDocumentRequest document){
        return documentService.editDocument(document);

    }


    // Add the session to room
    public void addToRoom(String id, WebSocketSession sessionId) {
        CollaborativeDocument document = documentService.findDocumentById(id);
        if (document == null) {
            return;
        }
        rooms.computeIfAbsent(
                id,
                key -> ConcurrentHashMap.newKeySet()
        ).add(sessionId);

        int membersCount = rooms.getOrDefault(id, Collections.emptySet()).size();
        System.out.println("Current count of room members is : " + membersCount);
    }

    public Set<WebSocketSession> getSessionsById(String id){
        Set<WebSocketSession> tempSessionHandler;
         tempSessionHandler =  rooms.get(id);
                return tempSessionHandler;
    }


       // remove the session  from room
    public void  removeFromRoom(String id, WebSocketSession sessionId) {
        Set<WebSocketSession> roomSession = rooms.get(id);

        // 1. Safety check: If room doesn't exist, return false
        if (roomSession == null) {
            System.out.println("Room is already empty !! ");
            return;
        }

        // 2. Remove session and check if it was actually present
        if(roomSession.remove(sessionId)){
            System.out.println("Session  :: " + sessionId +" Removed  from room " + id) ;
        }


        // 3. Clean up the room if it's now empty
        if (roomSession.isEmpty()) {
            rooms.remove(id);
        }


    }
}

