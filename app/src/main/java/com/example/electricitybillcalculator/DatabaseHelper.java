
package com.example.electricitybillcalculator;


import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "ElectricityBill.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_BILL = "electricity_bill";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE " + TABLE_BILL + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "month TEXT, " +
                "units INTEGER, " +
                "rebate INTEGER, " +
                "totalCharges REAL, " +
                "finalCost REAL)";

        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILL);
        onCreate(db);
    }

    // Insert electricity bill
    public boolean insertBill(String month, int units,
                              int rebate, double totalCharges,
                              double finalCost) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("month", month);
        values.put("units", units);
        values.put("rebate", rebate);
        values.put("totalCharges", totalCharges);
        values.put("finalCost", finalCost);

        long result = db.insert(TABLE_BILL, null, values);

        return result != -1;
    }

    public Cursor getAllBills() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT id AS _id, month, finalCost " +
                        "FROM electricity_bill ORDER BY id DESC",
                null
        );
    }

    // Get one bill by ID
    public Cursor getBillById(int id) {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM electricity_bill WHERE id = ?",
                new String[]{String.valueOf(id)}
        );
    }

    // Update existing bill
    public boolean updateBill(
            int id,
            String month,
            int units,
            int rebate,
            double totalCharges,
            double finalCost) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("month", month);
        values.put("units", units);
        values.put("rebate", rebate);
        values.put("totalCharges", totalCharges);
        values.put("finalCost", finalCost);

        int result = db.update(
                "electricity_bill",
                values,
                "id = ?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }

    // Delete bill
    public boolean deleteBill(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                "electricity_bill",
                "id = ?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }

}

