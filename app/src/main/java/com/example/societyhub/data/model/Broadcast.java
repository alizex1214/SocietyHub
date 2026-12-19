package com.example.societyhub.data.model;

/** A post on the Broadcast page: either a NEWS update or an EVENT announcement from one society. */
public class Broadcast {
    public final long id, societyId;
    public final String societyName, societyEmoji, type, title, body, eventDate, location, createdAt;

    public Broadcast(long id, long societyId, String societyName, String societyEmoji, String type,
                     String title, String body, String eventDate, String location, String createdAt) {
        this.id = id; this.societyId = societyId; this.societyName = societyName; this.societyEmoji = societyEmoji;
        this.type = type; this.title = title; this.body = body; this.eventDate = eventDate;
        this.location = location; this.createdAt = createdAt;
    }

    public boolean isEvent() { return "EVENT".equals(type); }
}
