package com.example.mobileexpensetracker.data.repository;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.mobileexpensetracker.data.database.DatabaseHelper;
import com.example.mobileexpensetracker.model.Transaction;

import java.util.ArrayList;
import java.util.List;

public class TransactionRepository {
    private final DatabaseHelper databaseHelper;
    public TransactionRepository(Context context) {
        databaseHelper = new DatabaseHelper(context);
    }
    public long insert(Transaction transaction) {
        SQLiteDatabase db = databaseHelper.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("title", transaction.getTitle());
        values.put("amount", transaction.getAmount());
        values.put("type", transaction.getType());
        values.put("category", transaction.getCategory());
        values.put("date", transaction.getDate());
        values.put("description", transaction.getDescription());

        return db.insert(
                "transactions",
                null,
                values
        );
    }

    public List<Transaction> getAll() {
        SQLiteDatabase db = databaseHelper.getReadableDatabase();

        List<Transaction> transactions = new ArrayList<>();

        try (Cursor cursor = db.query(
                "transactions",
                null,
                null,
                null,
                null,
                null,
                "date" + " DESC, " +
                        "id" + " DESC"
        )) {
            while (cursor.moveToNext()) {
                Transaction transaction = new Transaction(
                        cursor.getLong(cursor.getColumnIndexOrThrow(
                                "id"
                        )),
                        cursor.getString(cursor.getColumnIndexOrThrow(
                                "title"
                        )),
                        cursor.getLong(cursor.getColumnIndexOrThrow(
                                "amount"
                        )),
                        cursor.getString(cursor.getColumnIndexOrThrow(
                                "type"
                        )),
                        cursor.getString(cursor.getColumnIndexOrThrow(
                                "category"
                        )),
                        cursor.getString(cursor.getColumnIndexOrThrow(
                                "date"
                        )),
                        cursor.getString(cursor.getColumnIndexOrThrow(
                                "description"
                        ))
                );

                transactions.add(transaction);
            }
        }

        return transactions;
    }

    public void close() {
        databaseHelper.close();
    }

}
