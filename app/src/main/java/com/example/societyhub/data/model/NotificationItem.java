package com.example.societyhub.data.model;

public class NotificationItem {
    public final long id;
    public final String title, message, date;
    public boolean read;

    public NotificationItem(long id, String title, String message, String date, boolean read) {
        this.id = id; this.title = title; this.message = message; this.date = date; this.read = read;
    }
}
