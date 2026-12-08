package com.technova.helpdesk.model;

import java.time.LocalDateTime;

/**
 * One message in the customer's session-scoped assistant conversation.
 */
public class ChatMessage {

    private final String sender;
    private final String content;
    private final LocalDateTime createdAt;

    public ChatMessage(String sender, String content) {
        this.sender = sender;
        this.content = content;
        this.createdAt = LocalDateTime.now();
    }

    public String getSender() {
        return sender;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
