package com.example.societyhub.data.model;

public class Member {
    public final long id;
    public final String name, role, email, department;

    public Member(long id, String name, String role, String email, String department) {
        this.id = id; this.name = name; this.role = role; this.email = email; this.department = department;
    }
}
