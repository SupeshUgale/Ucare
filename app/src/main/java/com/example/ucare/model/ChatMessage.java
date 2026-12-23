package com.example.ucare.model;

/**
 * Chat message shared between AI Health Assistant and Linked Doctor conversation modes.
 */
public class ChatMessage {

    public enum Channel {
        AI_ASSISTANT,
        DOCTOR
    }

    public enum Sender {
        PATIENT,
        ASSISTANT_OR_DOCTOR
    }

    private final long id;
    private final Channel channel;
    private final Sender sender;
    private final String senderName;
    private final String content;
    private final String timeLabel;

    public ChatMessage(long id, Channel channel, Sender sender, String senderName,
                       String content, String timeLabel) {
        this.id = id;
        this.channel = channel;
        this.sender = sender;
        this.senderName = senderName;
        this.content = content;
        this.timeLabel = timeLabel;
    }

    public long getId() {
        return id;
    }

    public Channel getChannel() {
        return channel;
    }

    public Sender getSender() {
        return sender;
    }

    public String getSenderName() {
        return senderName;
    }

    public String getContent() {
        return content;
    }

    public String getTimeLabel() {
        return timeLabel;
    }
}
