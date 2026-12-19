package com.example.societyhub.data.model;

public class User {
    public static final String ROLE_STUDENT = "STUDENT";
    public static final String ROLE_ADMIN = "ADMIN";

    public final long id;
    public final String name, email, studentId, department, role;
    public final int societyId;   // the society an ADMIN manages (0 for students)

    public User(long id, String name, String email, String studentId, String department, String role, int societyId) {
        this.id = id; this.name = name; this.email = email; this.studentId = studentId;
        this.department = department; this.role = role; this.societyId = societyId;
    }

    public boolean isAdmin() { return ROLE_ADMIN.equals(role); }
}
