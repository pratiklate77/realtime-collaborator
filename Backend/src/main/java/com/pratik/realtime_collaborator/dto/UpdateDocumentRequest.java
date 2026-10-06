package com.pratik.realtime_collaborator.dto;

public class UpdateDocumentRequest {
    private String id;
    private String title;
    private String content;
    private long curruntVersion;

    public String getId() {
        return id;
    }
    public void  setId(String id){
        this.id = id;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setCurruntVersion(long curruntVersion){this.curruntVersion = curruntVersion;}

    public long getCurruntVersion() {
        return curruntVersion;
    }
}
