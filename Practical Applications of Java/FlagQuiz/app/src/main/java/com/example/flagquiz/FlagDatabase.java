package com.example.flagquiz;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FlagDatabase extends SQLiteOpenHelper {
    private static final String DB_NAME = "flag_quiz.db";
    private static final int DB_VERSION = 1;

    public FlagDatabase(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE flags (id INTEGER PRIMARY KEY AUTOINCREMENT, country TEXT NOT NULL, emoji TEXT NOT NULL)");
        String[][] seed = {
            {"Argentina","🇦🇷"}, {"Brazil","🇧🇷"}, {"Canada","🇨🇦"},
            {"France","🇫🇷"}, {"Germany","🇩🇪"}, {"Italy","🇮🇹"},
            {"Japan","🇯🇵"}, {"Poland","🇵🇱"}, {"Spain","🇪🇸"},
            {"Ukraine","🇺🇦"}, {"United Kingdom","🇬🇧"}, {"United States","🇺🇸"},
            {"Australia","🇦🇺"}, {"India","🇮🇳"}, {"Sweden","🇸🇪"}
        };
        for (String[] row : seed) {
            ContentValues values = new ContentValues();
            values.put("country", row[0]);
            values.put("emoji", row[1]);
            db.insert("flags", null, values);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS flags");
        onCreate(db);
    }

    public List<Flag> getAllFlags() {
        List<Flag> flags = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.rawQuery("SELECT country, emoji FROM flags ORDER BY country", null)) {
            while (cursor.moveToNext()) {
                flags.add(new Flag(cursor.getString(0), cursor.getString(1)));
            }
        }
        Collections.shuffle(flags);
        return flags;
    }
}
