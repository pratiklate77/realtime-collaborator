package com.pratik.realtime_collaborator.mapper;

import com.pratik.realtime_collaborator.dto.EditDocumentRequest;
import com.pratik.realtime_collaborator.dto.UpdateDocumentRequest;
import com.pratik.realtime_collaborator.model.CollaborativeDocument;
import org.springframework.stereotype.Component;

@Component
public class DocumentMapper {

    public void updateDocument( CollaborativeDocument document, EditDocumentRequest request){
        document.setTitle(request.getTitle());
        document.setCurrentContent(request.getCurrentContent());
        document.setCurrentVersion(document.getCurrentVersion() + 1);

    }
}
