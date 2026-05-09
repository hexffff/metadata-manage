/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.hxf.api.dto.chat.ChatMessageResponse
 *  com.hxf.api.dto.chat.ChatSessionResponse
 *  org.springframework.jdbc.core.JdbcTemplate
 *  org.springframework.stereotype.Component
 */
package com.hxf.chat.store;

import com.hxf.api.dto.chat.ChatMessageResponse;
import com.hxf.api.dto.chat.ChatSessionResponse;
import java.sql.Timestamp;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class ChatSessionStore {
    private final JdbcTemplate jdbcTemplate;

    public ChatSessionStore(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public ChatSessionResponse createSession(String title) {
        String id = UUID.randomUUID().toString().replace("-", "");
        String finalTitle = title == null || title.isBlank() ? "新会话" : title.trim();
        this.jdbcTemplate.update("INSERT INTO mm_chat_session(id, title, summary) VALUES (?, ?, ?)",
                new Object[] { id, finalTitle, "" });
        return this.getSession(id);
    }

    public ChatSessionResponse getSession(String sessionId) {
        List list = this.jdbcTemplate.query(
                "SELECT id, title, summary, last_message_at, created_at FROM mm_chat_session WHERE id = ?",
                (rs, rowNum) -> {
                    Timestamp createdAt;
                    ChatSessionResponse response = new ChatSessionResponse();
                    response.setId(rs.getString("id"));
                    response.setTitle(rs.getString("title"));
                    response.setSummary(rs.getString("summary"));
                    Timestamp lastMessageAt = rs.getTimestamp("last_message_at");
                    if (lastMessageAt != null) {
                        response.setLastMessageAt(lastMessageAt.toLocalDateTime());
                    }
                    if ((createdAt = rs.getTimestamp("created_at")) != null) {
                        response.setCreatedAt(createdAt.toLocalDateTime());
                    }
                    return response;
                }, new Object[] { sessionId });
        return list.isEmpty() ? null : (ChatSessionResponse) list.get(0);
    }

    public List<ChatSessionResponse> listSessions(Integer limit) {
        int finalLimit = Math.max(1, Math.min(limit == null ? 20 : limit, 200));
        return this.jdbcTemplate.query(
                "SELECT id, title, summary, last_message_at, created_at FROM mm_chat_session ORDER BY COALESCE(last_message_at, created_at) DESC LIMIT ?",
                (rs, rowNum) -> {
                    Timestamp createdAt;
                    ChatSessionResponse response = new ChatSessionResponse();
                    response.setId(rs.getString("id"));
                    response.setTitle(rs.getString("title"));
                    response.setSummary(rs.getString("summary"));
                    Timestamp lastMessageAt = rs.getTimestamp("last_message_at");
                    if (lastMessageAt != null) {
                        response.setLastMessageAt(lastMessageAt.toLocalDateTime());
                    }
                    if ((createdAt = rs.getTimestamp("created_at")) != null) {
                        response.setCreatedAt(createdAt.toLocalDateTime());
                    }
                    return response;
                }, new Object[] { finalLimit });
    }

    public List<ChatMessageResponse> listMessages(String sessionId, Integer limit) {
        int finalLimit = Math.max(1, Math.min(limit == null ? 100 : limit, 500));
        List descList = this.jdbcTemplate.query(
                "SELECT id, session_id, role, content, references_text, created_at FROM mm_chat_message WHERE session_id = ? ORDER BY created_at DESC LIMIT ?",
                (rs, rowNum) -> {
                    ChatMessageResponse response = new ChatMessageResponse();
                    response.setId(rs.getString("id"));
                    response.setSessionId(rs.getString("session_id"));
                    response.setRole(rs.getString("role"));
                    response.setContent(rs.getString("content"));
                    response.setReferences(rs.getString("references_text"));
                    Timestamp createdAt = rs.getTimestamp("created_at");
                    if (createdAt != null) {
                        response.setCreatedAt(createdAt.toLocalDateTime());
                    }
                    return response;
                }, new Object[] { sessionId, finalLimit });
        Collections.reverse(descList);
        return descList;
    }

    public void appendMessage(String sessionId, String role, String content, String referencesText) {
        String id = UUID.randomUUID().toString().replace("-", "");
        this.jdbcTemplate.update(
                "INSERT INTO mm_chat_message(id, session_id, role, content, references_text) VALUES (?, ?, ?, ?, ?)",
                new Object[] { id, sessionId, role, content, referencesText });
        this.jdbcTemplate.update(
                "UPDATE mm_chat_session SET last_message_at = CURRENT_TIMESTAMP, updated_at = CURRENT_TIMESTAMP WHERE id = ?",
                new Object[] { sessionId });
    }

    public int countMessages(String sessionId) {
        Integer count = (Integer) this.jdbcTemplate.queryForObject(
                "SELECT COUNT(1) FROM mm_chat_message WHERE session_id = ?", Integer.class, new Object[] { sessionId });
        return count == null ? 0 : count;
    }

    public void updateSummary(String sessionId, String summary) {
        this.jdbcTemplate.update("UPDATE mm_chat_session SET summary = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?",
                new Object[] { summary, sessionId });
    }

    public String getSummary(String sessionId) {
        List list = this.jdbcTemplate.query("SELECT summary FROM mm_chat_session WHERE id = ?",
                (rs, rowNum) -> rs.getString("summary"), new Object[] { sessionId });
        return list.isEmpty() ? "" : (list.get(0) == null ? "" : (String) list.get(0));
    }

    public boolean sessionExists(String sessionId) {
        Integer count = (Integer) this.jdbcTemplate.queryForObject("SELECT COUNT(1) FROM mm_chat_session WHERE id = ?",
                Integer.class, new Object[] { sessionId });
        return count != null && count > 0;
    }

    public String ensureSession(String sessionId, String title) {
        if (sessionId != null && !sessionId.isBlank() && this.sessionExists(sessionId)) {
            return sessionId;
        }
        ChatSessionResponse session = this.createSession(title);
        return session.getId();
    }

    public void deleteSession(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            throw new IllegalArgumentException("会话ID不能为空");
        }
        this.jdbcTemplate.update("DELETE FROM mm_chat_message WHERE session_id = ?", new Object[] { sessionId });
        int affected = this.jdbcTemplate.update("DELETE FROM mm_chat_session WHERE id = ?", new Object[] { sessionId });
        if (affected == 0) {
            throw new IllegalArgumentException("会话不存在或已删除");
        }
    }

    public String makeSessionTitle(String message) {
        if (message == null || message.isBlank()) {
            return "新会话";
        }
        String content = message.trim().replaceAll("\\s+", " ");
        if (content.length() <= 24) {
            return content;
        }
        return content.substring(0, 24);
    }

    public void touchSession(String sessionId) {
        this.jdbcTemplate.update("UPDATE mm_chat_session SET updated_at = CURRENT_TIMESTAMP WHERE id = ?",
                new Object[] { sessionId });
    }
}
