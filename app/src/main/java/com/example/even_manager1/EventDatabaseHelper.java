package com.example.even_manager1;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class EventDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "EventManager.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_EVENTS = "events";

    public static final String COL_ID = "id";
    public static final String COL_NAME = "name";
    public static final String COL_DATE = "event_date";
    public static final String COL_LOCATION = "location";
    public static final String COL_ORGANISER = "organiser";
    public static final String COL_TYPE = "event_type";
    public static final String COL_STATUS = "event_status";

    public EventDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_TABLE = "CREATE TABLE " + TABLE_EVENTS + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NAME + " TEXT NOT NULL, "
                + COL_DATE + " TEXT NOT NULL, "
                + COL_LOCATION + " TEXT NOT NULL, "
                + COL_ORGANISER + " TEXT NOT NULL, "
                + COL_TYPE + " TEXT NOT NULL, "
                + COL_STATUS + " TEXT NOT NULL"
                + ")";

        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EVENTS);
        onCreate(db);
    }

    // INSERT EVENT BY PARAMETERS
    public long insertEvent(String name, String date, String location, String organiser, String type, String status) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_NAME, name);
        values.put(COL_DATE, date);
        values.put(COL_LOCATION, location);
        values.put(COL_ORGANISER, organiser);
        values.put(COL_TYPE, type);
        values.put(COL_STATUS, status);

        return db.insert(TABLE_EVENTS, null, values);
    }

    // INSERT EVENT BY OBJECT
    public long insertEvent(Event event) {
        return insertEvent(
                event.getName(),
                event.getDate(),
                event.getLocation(),
                event.getOrganiser(),
                event.getType(),
                event.getStatus()
        );
    }

    // GET ALL EVENTS AS CURSOR
    public Cursor getAllEvents() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(
                TABLE_EVENTS,
                null,
                null,
                null,
                null,
                null,
                COL_ID + " DESC"
        );
    }

    // GET ALL EVENTS AS LIST
    public List<Event> getAllEventsList() {
        List<Event> eventList = new ArrayList<>();
        Cursor cursor = getAllEvents();
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID));
                    String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME));
                    String date = cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE));
                    String location = cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCATION));
                    String organiser = cursor.getString(cursor.getColumnIndexOrThrow(COL_ORGANISER));
                    String type = cursor.getString(cursor.getColumnIndexOrThrow(COL_TYPE));
                    String status = cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS));

                    eventList.add(new Event(id, name, date, location, organiser, type, status));
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        return eventList;
    }

    // UPDATE EVENT BY PARAMETERS
    public int updateEvent(int id, String name, String date, String location, String organiser, String type, String status) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_NAME, name);
        values.put(COL_DATE, date);
        values.put(COL_LOCATION, location);
        values.put(COL_ORGANISER, organiser);
        values.put(COL_TYPE, type);
        values.put(COL_STATUS, status);

        return db.update(
                TABLE_EVENTS,
                values,
                COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );
    }

    // UPDATE EVENT BY OBJECT
    public int updateEvent(Event event) {
        return updateEvent(
                event.getId(),
                event.getName(),
                event.getDate(),
                event.getLocation(),
                event.getOrganiser(),
                event.getType(),
                event.getStatus()
        );
    }

    // DELETE EVENT BY ID
    public int deleteEvent(int id) {
        SQLiteDatabase db = this.getWritableDatabase();

        return db.delete(
                TABLE_EVENTS,
                COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );
    }
}
