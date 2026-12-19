package com.example.societyhub.data.repo;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import com.example.societyhub.data.local.DatabaseHelper;
import com.example.societyhub.data.model.Broadcast;
import com.example.societyhub.data.model.Member;
import com.example.societyhub.data.model.NotificationItem;
import com.example.societyhub.data.model.Society;

/** Single access point for societies, memberships, broadcasts, members and notifications. */
public class SocietyRepository {
    private final DatabaseHelper helper;

    public SocietyRepository(Context ctx) { helper = DatabaseHelper.get(ctx); }

    private static String s(Cursor c, String col) { return c.getString(c.getColumnIndexOrThrow(col)); }
    private static long l(Cursor c, String col) { return c.getLong(c.getColumnIndexOrThrow(col)); }
    private static int i(Cursor c, String col) { return c.getInt(c.getColumnIndexOrThrow(col)); }
    private static String now() { return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(new Date()); }
    private static String today() { return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()); }

    // ---------------- societies & memberships ----------------

    /** All societies, each flagged with whether this user has joined and how many members it has. */
    public List<Society> getSocieties(long userId, boolean joinedOnly, boolean notJoinedOnly) {
        String sql = "SELECT s.id, s.name, s.emoji, s.description, " +
                "(SELECT COUNT(*) FROM memberships m WHERE m.society_id = s.id) AS cnt, " +
                "(SELECT COUNT(*) FROM memberships m WHERE m.society_id = s.id AND m.user_id = ?) AS joined " +
                "FROM societies s ORDER BY s.name";
        List<Society> out = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(userId)})) {
            while (c.moveToNext()) {
                boolean joined = i(c, "joined") > 0;
                if (joinedOnly && !joined) continue;
                if (notJoinedOnly && joined) continue;
                out.add(new Society(l(c, "id"), s(c, "name"), s(c, "emoji"), s(c, "description"), i(c, "cnt"), joined));
            }
        }
        return out;
    }

    public String getSocietyName(long societyId) {
        try (Cursor c = helper.getReadableDatabase().query("societies", new String[]{"name"}, "id = ?",
                new String[]{String.valueOf(societyId)}, null, null, null)) {
            return c.moveToFirst() ? c.getString(0) : "Society";
        }
    }

    public boolean join(long userId, Society society) {
        ContentValues v = new ContentValues();
        v.put("user_id", userId);
        v.put("society_id", society.id);
        v.put("joined_at", today());
        long row = helper.getWritableDatabase().insertWithOnConflict("memberships", null, v, SQLiteDatabase.CONFLICT_IGNORE);
        if (row == -1) return false;
        addNotification(userId, "Welcome to " + society.name, "You joined " + society.name + ". Watch the Broadcast page for their updates.");
        return true;
    }

    public void leave(long userId, long societyId) {
        helper.getWritableDatabase().delete("memberships", "user_id = ? AND society_id = ?",
                new String[]{String.valueOf(userId), String.valueOf(societyId)});
    }

    // ---------------- broadcasts ----------------

    /** @param onlyJoined true = only posts from societies this user has joined. */
    public List<Broadcast> getBroadcasts(long userId, boolean onlyJoined) {
        String sql = "SELECT b.*, s.name AS sname, s.emoji AS semoji FROM broadcasts b " +
                "JOIN societies s ON s.id = b.society_id " +
                (onlyJoined ? "WHERE b.society_id IN (SELECT society_id FROM memberships WHERE user_id = ?) " : "") +
                "ORDER BY b.created_at DESC, b.id DESC";
        List<Broadcast> out = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, onlyJoined ? new String[]{String.valueOf(userId)} : null)) {
            while (c.moveToNext())
                out.add(new Broadcast(l(c, "id"), l(c, "society_id"), s(c, "sname"), s(c, "semoji"), s(c, "type"),
                        s(c, "title"), s(c, "body"), s(c, "event_date"), s(c, "location"), s(c, "created_at")));
        }
        return out;
    }

    /** Admin action: publish a post and notify every member of that society (except the poster). */
    public void postBroadcast(long societyId, long posterId, String type, String title, String body, String eventDate, String location) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("society_id", societyId);
        v.put("type", type);
        v.put("title", title);
        v.put("body", body);
        v.put("event_date", eventDate);
        v.put("location", location);
        v.put("created_at", now());
        db.insert("broadcasts", null, v);

        String name = getSocietyName(societyId);
        String prefix = "EVENT".equals(type) ? "New event: " : "New update: ";
        try (Cursor c = db.query("memberships", new String[]{"user_id"}, "society_id = ?",
                new String[]{String.valueOf(societyId)}, null, null, null)) {
            while (c.moveToNext()) {
                long uid = c.getLong(0);
                if (uid != posterId) addNotification(uid, prefix + title, name + " posted on the Broadcast page.");
            }
        }
    }

    // ---------------- members (admin) ----------------

    public List<Member> getMembers(long societyId) {
        String sql = "SELECT u.id, u.name, u.email, u.department, u.role FROM memberships m " +
                "JOIN users u ON u.id = m.user_id WHERE m.society_id = ? ORDER BY u.name";
        List<Member> out = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(sql, new String[]{String.valueOf(societyId)})) {
            while (c.moveToNext())
                out.add(new Member(l(c, "id"), s(c, "name"), "ADMIN".equals(s(c, "role")) ? "Admin" : "Member",
                        s(c, "email"), s(c, "department")));
        }
        return out;
    }

    public void removeMember(long userId, long societyId) { leave(userId, societyId); }

    // ---------------- notifications ----------------

    private void addNotification(long userId, String title, String message) {
        ContentValues v = new ContentValues();
        v.put("user_id", userId);
        v.put("title", title);
        v.put("message", message);
        v.put("date", today());
        v.put("is_read", 0);
        helper.getWritableDatabase().insert("notifications", null, v);
    }

    public List<NotificationItem> getNotifications(long userId) {
        List<NotificationItem> out = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().query("notifications", null, "user_id = ?",
                new String[]{String.valueOf(userId)}, null, null, "date DESC, id DESC")) {
            while (c.moveToNext())
                out.add(new NotificationItem(l(c, "id"), s(c, "title"), s(c, "message"), s(c, "date"), i(c, "is_read") == 1));
        }
        return out;
    }

    public int countUnread(long userId) {
        return (int) DatabaseUtils.queryNumEntries(helper.getReadableDatabase(), "notifications",
                "user_id = ? AND is_read = 0", new String[]{String.valueOf(userId)});
    }

    public void markRead(long id) {
        ContentValues v = new ContentValues();
        v.put("is_read", 1);
        helper.getWritableDatabase().update("notifications", v, "id = ?", new String[]{String.valueOf(id)});
    }

    public void markAllRead(long userId) {
        ContentValues v = new ContentValues();
        v.put("is_read", 1);
        helper.getWritableDatabase().update("notifications", v, "user_id = ?", new String[]{String.valueOf(userId)});
    }
}
