package com.example.lab_assignment_1;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public DatabaseHelper(Context context) {
        // "bills.db" is the name of our storage box
        super(context, "bills.db", null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Runs only once: create the table and its columns
        db.execSQL("CREATE TABLE bills (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "month TEXT, " +
                "unit INTEGER, " +
                "rebate INTEGER, " +
                "total REAL, " +
                "final_cost REAL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS bills");
        onCreate(db);
    }

    // Save one record. Returns false if saving failed.
    public boolean addBill(String month, int unit, int rebate, double total, double finalCost) {
        ContentValues values = new ContentValues();
        values.put("month", month);
        values.put("unit", unit);
        values.put("rebate", rebate);
        values.put("total", total);
        values.put("final_cost", finalCost);
        return getWritableDatabase().insert("bills", null, values) != -1;
    }

    // Read all records, arranged from January to December
    public Cursor getAllBills() {
        return getReadableDatabase().rawQuery(
                "SELECT * FROM bills ORDER BY " +
                        "instr('JanFebMarAprMayJunJulAugSepOctNovDec', substr(month, 1, 3)), id", null);
    }

    // Read one record using its id
    public Cursor getBill(long id) {
        return getReadableDatabase().rawQuery(
                "SELECT * FROM bills WHERE id = ?", new String[]{String.valueOf(id)});
    }

    // Change one record
    public boolean updateBill(long id, String month, int unit, int rebate, double total, double finalCost) {
        ContentValues values = new ContentValues();
        values.put("month", month);
        values.put("unit", unit);
        values.put("rebate", rebate);
        values.put("total", total);
        values.put("final_cost", finalCost);
        return getWritableDatabase().update("bills", values, "id = ?",
                new String[]{String.valueOf(id)}) > 0;
    }

    // Throw away one record
    public void deleteBill(long id) {
        getWritableDatabase().delete("bills", "id = ?", new String[]{String.valueOf(id)});
    }

    // How many records do we have?
    public long countBills() {
        return DatabaseUtils.queryNumEntries(getReadableDatabase(), "bills");
    }
}