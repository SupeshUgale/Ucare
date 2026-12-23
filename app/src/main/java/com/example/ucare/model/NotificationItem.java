package com.example.ucare.model;

/**
 * Notification entry displayed in the notification bell drawer.
 */
public class NotificationItem {

    public enum Category {
        MEDICATION,
        WELLNESS,
        DOCTOR,
        SOS_ALERT
    }

    private final long id;
    private final String title;
    private final String message;
    private final String timeLabel;
    private final Category category;
    private boolean read;

    public NotificationItem(long id, String title, String message, String timeLabel,
                            Category category, boolean read) {
        this.id = id;
        this.title = title;
        this.message = message;
        this.timeLabel = timeLabel;
        this.category = category;
        this.read = read;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public String getTimeLabel() {
        return timeLabel;
    }

    public Category getCategory() {
        return category;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }
}
