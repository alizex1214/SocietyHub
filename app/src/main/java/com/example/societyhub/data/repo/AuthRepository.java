package com.example.societyhub.data.repo;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;

import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import com.example.societyhub.data.local.DatabaseHelper;
import com.example.societyhub.data.model.User;
import com.example.societyhub.util.HashUtil;

public class AuthRepository {
    private static final long RESET_TTL_MS = 10 * 60 * 1000L;

    private final DatabaseHelper helper;
    private final SharedPreferences resetPrefs;

    public AuthRepository(Context ctx) {
        helper = DatabaseHelper.get(ctx);
        resetPrefs = ctx.getApplicationContext().getSharedPreferences("reset_codes", Context.MODE_PRIVATE);
    }

    public boolean emailExists(String email) {
        SQLiteDatabase db = helper.getReadableDatabase();
        return DatabaseUtils.queryNumEntries(db, "users", "email = ?", new String[]{email.toLowerCase(Locale.ROOT)}) > 0;
    }

    /**
     * @param role       User.ROLE_STUDENT or User.ROLE_ADMIN
     * @param societyId  the society an admin manages (ignored for students)
     */
    public boolean register(String name, String email, String studentId, String dept, String role, int societyId, String password) {
        email = email.toLowerCase(Locale.ROOT);
        if (emailExists(email)) return false;
        boolean admin = User.ROLE_ADMIN.equals(role);

        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("email", email);
        v.put("student_id", studentId);
        v.put("department", dept);
        v.put("role", role);
        v.put("society_id", admin ? societyId : 0);
        v.put("password_hash", HashUtil.hashPassword(email, password));
        long id = helper.getWritableDatabase().insert("users", null, v);
        if (id == -1) return false;

        if (admin && societyId > 0) {   // admins are automatically members of the society they run
            ContentValues m = new ContentValues();
            m.put("user_id", id);
            m.put("society_id", societyId);
            m.put("joined_at", new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()));
            helper.getWritableDatabase().insertWithOnConflict("memberships", null, m, SQLiteDatabase.CONFLICT_IGNORE);
        }
        return true;
    }

    /** @return the user, or null if credentials are wrong. */
    public User login(String email, String password) {
        email = email.toLowerCase(Locale.ROOT);
        try (Cursor c = helper.getReadableDatabase().query("users", null,
                "email = ? AND password_hash = ?",
                new String[]{email, HashUtil.hashPassword(email, password)}, null, null, null)) {
            return c.moveToFirst() ? fromCursor(c) : null;
        }
    }

    public User getUser(long id) {
        try (Cursor c = helper.getReadableDatabase().query("users", null, "id = ?",
                new String[]{String.valueOf(id)}, null, null, null)) {
            return c.moveToFirst() ? fromCursor(c) : null;
        }
    }

    /** Demo "email": the code is returned so the UI can show it. Valid for 10 minutes. */
    public String createResetCode(String email) {
        email = email.toLowerCase(Locale.ROOT);
        if (!emailExists(email)) return null;
        String code = String.format(Locale.US, "%06d", new SecureRandom().nextInt(1_000_000));
        resetPrefs.edit().putString(email, code + ":" + (System.currentTimeMillis() + RESET_TTL_MS)).apply();
        return code;
    }

    public boolean resetPassword(String email, String code, String newPassword) {
        email = email.toLowerCase(Locale.ROOT);
        String stored = resetPrefs.getString(email, null);
        if (stored == null) return false;
        String[] parts = stored.split(":");
        if (parts.length != 2 || !parts[0].equals(code) || System.currentTimeMillis() > Long.parseLong(parts[1])) return false;
        ContentValues v = new ContentValues();
        v.put("password_hash", HashUtil.hashPassword(email, newPassword));
        int rows = helper.getWritableDatabase().update("users", v, "email = ?", new String[]{email});
        if (rows > 0) resetPrefs.edit().remove(email).apply();
        return rows > 0;
    }

    private static User fromCursor(Cursor c) {
        return new User(c.getLong(c.getColumnIndexOrThrow("id")),
                c.getString(c.getColumnIndexOrThrow("name")),
                c.getString(c.getColumnIndexOrThrow("email")),
                c.getString(c.getColumnIndexOrThrow("student_id")),
                c.getString(c.getColumnIndexOrThrow("department")),
                c.getString(c.getColumnIndexOrThrow("role")),
                c.getInt(c.getColumnIndexOrThrow("society_id")));
    }
}
