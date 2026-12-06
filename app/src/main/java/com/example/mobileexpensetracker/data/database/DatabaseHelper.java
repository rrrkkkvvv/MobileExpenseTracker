package com.example.mobileexpensetracker.data.database;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "expense_tracker.db";
    private static final String CREATE_TRANSACTIONS_TABLE =
            "CREATE TABLE transactions" + " (" +
                      "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                      "title TEXT NOT NULL, " +
                      "amount INTEGER NOT NULL, " +
                      "type TEXT NOT NULL, " +
                      "category TEXT NOT NULL, " +
                      "date TEXT NOT NULL, " +
                      "description TEXT" +
                    ")";
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        sqLiteDatabase.execSQL(CREATE_TRANSACTIONS_TABLE);

    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {

    }
}
