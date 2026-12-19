package com.example.societyhub.data.local;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

import com.example.societyhub.util.HashUtil;

/** Local SQLite database. Created and seeded with sample societies, users and posts on first launch. */
public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "society.db";
    private static final int DB_VERSION = 2;
    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper get(Context ctx) {
        if (instance == null) instance = new DatabaseHelper(ctx.getApplicationContext());
        return instance;
    }

    private DatabaseHelper(Context ctx) { super(ctx, DB_NAME, null, DB_VERSION); }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, " +
                "email TEXT NOT NULL UNIQUE, student_id TEXT, department TEXT, role TEXT NOT NULL, " +
                "society_id INTEGER DEFAULT 0, password_hash TEXT NOT NULL)");
        db.execSQL("CREATE TABLE societies (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, emoji TEXT, description TEXT)");
        db.execSQL("CREATE TABLE memberships (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER NOT NULL, " +
                "society_id INTEGER NOT NULL, joined_at TEXT, UNIQUE(user_id, society_id))");
        db.execSQL("CREATE TABLE broadcasts (id INTEGER PRIMARY KEY AUTOINCREMENT, society_id INTEGER NOT NULL, " +
                "type TEXT, title TEXT, body TEXT, event_date TEXT, location TEXT, created_at TEXT)");
        db.execSQL("CREATE TABLE notifications (id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER NOT NULL, " +
                "title TEXT, message TEXT, date TEXT, is_read INTEGER DEFAULT 0)");
        seed(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        for (String t : new String[]{"users", "societies", "memberships", "broadcasts", "notifications",
                "news", "events", "members", "transactions"})
            db.execSQL("DROP TABLE IF EXISTS " + t);
        onCreate(db);
    }

    private static String day(int offset) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DAY_OF_YEAR, offset);
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(c.getTime());
    }

    private static long ins(SQLiteDatabase db, String table, String... kv) {
        ContentValues v = new ContentValues();
        for (int i = 0; i + 1 < kv.length; i += 2) v.put(kv[i], kv[i + 1]);
        return db.insert(table, null, v);
    }

    private static long user(SQLiteDatabase db, String name, String email, String sid, String dept, String role, int societyId) {
        return ins(db, "users", "name", name, "email", email, "student_id", sid, "department", dept,
                "role", role, "society_id", String.valueOf(societyId),
                "password_hash", HashUtil.hashPassword(email, "Demo123"));
    }

    private static void member(SQLiteDatabase db, long userId, long societyId) {
        ins(db, "memberships", "user_id", String.valueOf(userId), "society_id", String.valueOf(societyId), "joined_at", day(-20));
    }

    private static void post(SQLiteDatabase db, int soc, String type, String title, String body, String eventDate, String loc, int daysAgo, String time) {
        ins(db, "broadcasts", "society_id", String.valueOf(soc), "type", type, "title", title, "body", body,
                "event_date", eventDate, "location", loc, "created_at", day(-daysAgo) + " " + time);
    }

    private void seed(SQLiteDatabase db) {
        // Societies (ids 1..7 - the order matches res/values/strings.xml "society_names")
        ins(db, "societies", "name", "Arts Society", "emoji", "🎨", "description", "Painting, sketching, calligraphy and campus exhibitions for every skill level.");
        ins(db, "societies", "name", "Dramatics Society", "emoji", "🎭", "description", "Stage plays, street theatre, auditions and acting workshops.");
        ins(db, "societies", "name", "Sports Society", "emoji", "⚽", "description", "Cricket, football, badminton and inter-university tournaments.");
        ins(db, "societies", "name", "Media Society", "emoji", "🎥", "description", "Photography, video production, podcasts and the campus newsletter.");
        ins(db, "societies", "name", "Debating Society", "emoji", "🎤", "description", "Public speaking, parliamentary debates and model UN practice.");
        ins(db, "societies", "name", "Music Society", "emoji", "🎵", "description", "Bands, open mics, choir and the annual music night.");
        ins(db, "societies", "name", "Computing Society", "emoji", "💻", "description", "Coding workshops, hackathons and tech talks.");

        // Demo accounts (password for all: Demo123)
        long student = user(db, "Demo Student", "student@society.edu", "CS-1001", "Computer Science", "STUDENT", 0);
        long admin = user(db, "Drama Admin", "admin@society.edu", "ADM-2001", "Arts & Humanities", "ADMIN", 2);
        long u3 = user(db, "Ayesha Khan", "ayesha@society.edu", "CS-1002", "Computer Science", "STUDENT", 0);
        long u4 = user(db, "Bilal Ahmed", "bilal@society.edu", "EE-1003", "Engineering", "STUDENT", 0);
        long u5 = user(db, "Sara Malik", "sara@society.edu", "BA-1004", "Business", "STUDENT", 0);
        long u6 = user(db, "Hamza Ali", "hamza@society.edu", "SC-1005", "Sciences", "STUDENT", 0);
        long u7 = user(db, "Zainab Noor", "zainab@society.edu", "AH-1006", "Arts & Humanities", "STUDENT", 0);

        member(db, student, 2); member(db, student, 3);   // demo student already joined Dramatics + Sports
        member(db, admin, 2);                              // an admin is automatically a member of their society
        member(db, u3, 1); member(db, u3, 2);
        member(db, u4, 1); member(db, u4, 3); member(db, u4, 5);
        member(db, u5, 4); member(db, u5, 5);
        member(db, u6, 2); member(db, u6, 6); member(db, u6, 7);
        member(db, u7, 3); member(db, u7, 7); member(db, u7, 1);

        post(db, 2, "EVENT", "Auditions: Spring Play", "Open auditions for our spring production. No experience needed, just bring a 1-minute monologue.", day(3), "Main Theatre", 1, "10:30");
        post(db, 3, "EVENT", "Inter-Society Cricket Match", "Dramatics vs Sports vs Media. Come cheer or sign up to play.", day(8), "Sports Ground", 1, "09:00");
        post(db, 7, "EVENT", "24-Hour Hackathon", "Teams of up to four. Prizes, mentors and free pizza.", day(14), "Lab 3, Engineering Block", 2, "15:00");
        post(db, 5, "EVENT", "Mock Debate Night", "Motion: 'This house believes social media does more good than harm.'", day(6), "Room B12", 2, "12:00");
        post(db, 4, "EVENT", "Campus Photography Walk", "Golden-hour walk with a pro photographer. Bring any camera.", day(10), "Campus Gardens", 3, "16:45");
        post(db, 1, "EVENT", "Live Painting Night", "Paint together while a live band plays. Supplies provided.", day(5), "Art Studio", 3, "18:00");
        post(db, 2, "NEWS", "Costume Workshop Recap", "Thanks to everyone who came to the costume workshop. Photos are now in the shared album.", "", "", 4, "11:15");
        post(db, 3, "NEWS", "New Gym Timings for Members", "Members can now use the university gym from 6am to 9pm on weekdays.", "", "", 5, "08:20");
        post(db, 6, "NEWS", "Band Sign-ups Are Open", "Form a band or join one. Sign-ups close at the end of the month.", "", "", 6, "14:10");
        post(db, 1, "NEWS", "Gallery Submissions Open", "Submit up to two artworks for the end-of-semester gallery.", "", "", 7, "13:00");

        // Notifications for the demo student
        ins(db, "notifications", "user_id", String.valueOf(student), "title", "New event: Auditions: Spring Play", "message", "Dramatics Society posted on the Broadcast page.", "date", day(-1), "is_read", "0");
        ins(db, "notifications", "user_id", String.valueOf(student), "title", "New event: Inter-Society Cricket Match", "message", "Sports Society posted on the Broadcast page.", "date", day(-1), "is_read", "0");
        ins(db, "notifications", "user_id", String.valueOf(student), "title", "Welcome to SocietyHub", "message", "Open Join Society to find more societies.", "date", day(-20), "is_read", "1");
    }
}
