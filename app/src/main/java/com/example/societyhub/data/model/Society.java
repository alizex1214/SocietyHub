package com.example.societyhub.data.model;

public class Society {
    public final long id;
    public final String name, emoji, description;
    public final int memberCount;
    public final boolean joined;

    public Society(long id, String name, String emoji, String description, int memberCount, boolean joined) {
        this.id = id; this.name = name; this.emoji = emoji; this.description = description;
        this.memberCount = memberCount; this.joined = joined;
    }
}
