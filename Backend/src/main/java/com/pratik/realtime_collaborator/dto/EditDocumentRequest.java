package com.pratik.realtime_collaborator.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EditDocumentRequest {
    private String action;
    private String id;
    private String title;

    private String currentContent;

    public String getAction() {
        return action;
    }

    public EditDocumentRequest(String action, String currentContent, String id, String title) {
        this.action = action;
        this.currentContent = currentContent;
        this.id = id;
        this.title = title;
    }

    public void setAction(String action) {
        this.action = action;
    }
    public String getCurrentContent() {
        return currentContent;
    }

    public void setCurrentContent(String currentContent) {
        this.currentContent = currentContent;
    }



    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }


    @Override
    public String toString() {
        return "EditDocumentRequest{" +
                "action='" + action + '\'' +
                ", id='" + id + '\'' +
                ", title='" + title + '\'' +
                ", currentContent='" + currentContent + '\'' +
                '}';
    }
}
