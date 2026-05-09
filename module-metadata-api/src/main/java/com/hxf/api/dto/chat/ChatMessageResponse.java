package com.hxf.api.dto.chat;

import java.time.LocalDateTime;

public class ChatMessageResponse
{
    private String id;
    private String sessionId;
    private String role;
    private String content;
    private String references;
    private LocalDateTime createdAt;

    public String getId()
    {
        return this.id;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    public String getSessionId()
    {
        return this.sessionId;
    }

    public void setSessionId(String sessionId)
    {
        this.sessionId = sessionId;
    }

    public String getRole()
    {
        return this.role;
    }

    public void setRole(String role)
    {
        this.role = role;
    }

    public String getContent()
    {
        return this.content;
    }

    public void setContent(String content)
    {
        this.content = content;
    }

    public String getReferences()
    {
        return this.references;
    }

    public void setReferences(String references)
    {
        this.references = references;
    }

    public LocalDateTime getCreatedAt()
    {
        return this.createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt)
    {
        this.createdAt = createdAt;
    }
}
