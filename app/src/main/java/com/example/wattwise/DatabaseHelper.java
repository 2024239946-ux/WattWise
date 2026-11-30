package com.example.wattwise;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "WattWise.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_NAME = "bills";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String query = "CREATE TABLE " + TABLE_NAME + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "month TEXT NOT NULL, " +
                "unit INTEGER NOT NULL, " +
                "rebate INTEGER NOT NULL, " +
                "total_charges REAL NOT NULL, " +
                "final_cost REAL NOT NULL)";

        db.execSQL(query);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // INSERT RECORD
    public boolean insertBill(String month, int unit,
                              int rebate, double totalCharges,
                              double finalCost) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("month", month);
        values.put("unit", unit);
        values.put("rebate", rebate);
        values.put("total_charges", totalCharges);
        values.put("final_cost", finalCost);

        long result = db.insert(TABLE_NAME, null, values);

        return result != -1;
    }

    // DISPLAY ALL RECORDS
    public Cursor getAllBills() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM " + TABLE_NAME +
                        " ORDER BY id DESC", null);
    }

    // VIEW SPECIFIC RECORD
    public Cursor getBill(int id) {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM " + TABLE_NAME +
                        " WHERE id = ?",
                new String[]{String.valueOf(id)});
    }

    // UPDATE RECORD
    public boolean updateBill(int id, String month,
                              int unit, int rebate,
                              double totalCharges,
                              double finalCost) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("month", month);
        values.put("unit", unit);
        values.put("rebate", rebate);
        values.put("total_charges", totalCharges);
        values.put("final_cost", finalCost);

        int result = db.update(
                TABLE_NAME,
                values,
                "id = ?",
                new String[]{String.valueOf(id)});

        return result > 0;
    }

    // DELETE RECORD
    public boolean deleteBill(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                TABLE_NAME,
                "id = ?",
                new String[]{String.valueOf(id)});

        return result > 0;
    }
}
