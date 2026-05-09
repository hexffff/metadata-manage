package com.hxf.api.dto.chat;

import java.time.LocalDateTime;

public class ChatSessionResponse
{
    private String id;
    private String title;
    private String summary;
    private LocalDateTime lastMessageAt;
    private LocalDateTime createdAt;

    public String getId()
    {
        return this.id;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    public String getTitle()
    {
        return this.title;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public String getSummary()
    {
        return this.summary;
    }

    public void setSummary(String summary)
    {
        this.summary = summary;
    }

    public LocalDateTime getLastMessageAt()
    {
        return this.lastMessageAt;
    }

    public void setLastMessageAt(LocalDateTime lastMessageAt)
    {
        this.lastMessageAt = lastMessageAt;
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
