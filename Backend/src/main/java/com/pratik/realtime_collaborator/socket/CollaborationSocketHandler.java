package com.pratik.realtime_collaborator.socket;

import com.pratik.realtime_collaborator.dto.EditDocumentRequest;
import com.pratik.realtime_collaborator.model.CollaborativeDocument;
import com.pratik.realtime_collaborator.service.CollaborationService;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import tools.jackson.databind.ObjectMapper;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class CollaborationSocketHandler extends TextWebSocketHandler {

    private final CollaborationService collaborationService;
    private final ObjectMapper objectMapper;
    private final Set<WebSocketSession> sessions = ConcurrentHashMap.newKeySet();

    public CollaborationSocketHandler(CollaborationService collaborationService, ObjectMapper objectMapper){
        this.collaborationService = collaborationService;
        this.objectMapper = objectMapper;

    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        super.afterConnectionEstablished( session);
        System.out.println("New Connection" + session.getId());


    }

    @Override
    public void handleTextMessage (WebSocketSession session, TextMessage message) throws Exception {
        String documentId = message.getPayload();

        session.sendMessage(new TextMessage("Echo " + documentId));
        session.sendMessage(new TextMessage("this is second reply"));
        System.out.println("prettyJson == " + documentId);


//  Map the incoming message to EditDocumentRequest DTO
        EditDocumentRequest editDocumentRequest = objectMapper.readValue(documentId, EditDocumentRequest.class);

        System.out.println(editDocumentRequest.toString());



// if the message says to connect to document
        if(editDocumentRequest.getAction().equalsIgnoreCase("join")){
            collaborationService.addToRoom(editDocumentRequest.getId(),session);
        }
//  To Edit the Document

        if(editDocumentRequest.getAction().equalsIgnoreCase("Edit")){
             CollaborativeDocument editedDocument = collaborationService.editDocument(editDocumentRequest);
            collaborationService.addToRoom(editDocumentRequest.getId(), session);


            Set<WebSocketSession> collabSessions = collaborationService.getSessionsById(editedDocument.getId());
            for (WebSocketSession c: collabSessions){
                c.sendMessage(new TextMessage(editDocumentRequest.toString()));
            }
        }


    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        super.afterConnectionClosed(session, status);
        // Remove the session from a room with documentId
        String roomId = (String) session.getAttributes().get("roomId");
        //collaborationService.removeFromRoom(roomId, session);

        System.out.println("Session Closed " + session.getId());





    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        System.out.println("Error : " + exception.getMessage());


    }
}
