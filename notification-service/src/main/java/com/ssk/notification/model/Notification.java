package com.ssk.notification.model;

import java.time.Instant;

public class Notification {

    public enum Channel {
        EMAIL, SMS, PUSH
    }

    private String id;
    private String tenantId;
    private String recipient;
    private String message;
    private Channel channel;
    private Instant sentAt;

    public Notification() {
    }

    public Notification(String id, String tenantId, String recipient,
                        String message, Channel channel, Instant sentAt) {
        this.id = id;
        this.tenantId = tenantId;
        this.recipient = recipient;
        this.message = message;
        this.channel = channel;
        this.sentAt = sentAt;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTenantId() { return tenantId; }
    public void setTenantId(String tenantId) { this.tenantId = tenantId; }
    public String getRecipient() { return recipient; }
    public void setRecipient(String recipient) { this.recipient = recipient; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public Channel getChannel() { return channel; }
    public void setChannel(Channel channel) { this.channel = channel; }
    public Instant getSentAt() { return sentAt; }
    public void setSentAt(Instant sentAt) { this.sentAt = sentAt; }
}
