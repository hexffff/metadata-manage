package com.hxf.api.dto.chat;

import java.util.ArrayList;
import java.util.List;

public class ChatAnswerResponse
{
    private String sessionId;
    private String answer;
    private List<String> references = new ArrayList();

    public String getSessionId()
    {
        return this.sessionId;
    }

    public void setSessionId(String sessionId)
    {
        this.sessionId = sessionId;
    }

    public String getAnswer()
    {
        return this.answer;
    }

    public void setAnswer(String answer)
    {
        this.answer = answer;
    }

    public List<String> getReferences()
    {
        return this.references;
    }

    public void setReferences(List<String> references)
    {
        this.references = references;
    }
}
