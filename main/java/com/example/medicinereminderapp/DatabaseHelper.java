package com.example.medicinereminderapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "MedicineReminder.db";
    private static final int DATABASE_VERSION = 1;

    //Table 1:
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "user_id";
    public static final String COL_USER_NAME = "user_name";
    public static final String COL_USER_AGE = "user_age";

    //Table 2:
    public static final String TABLE_MEDICATIONS = "medications";
    public static final String COL_MED_ID = "med_id";
    public static final String COL_MED_USER_FK = "user_id";
    public static final String COL_MED_NAME = "medicine_name";
    public static final String COL_MED_DOSAGE = "dosage";
    public static final String COL_MED_STOCK = "stock";

    //Table 3:
    public static final String TABLE_REMINDERS = "reminders";
    public static final String COL_REMINDER_ID = "reminder_id";
    public static final String COL_REMINDER_MED_FK = "med_id";
    public static final String COL_REMINDER_TIME = "reminder_time";
    public static final String COL_REMINDER_STATUS = "status";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USER_NAME + " TEXT, " +
                COL_USER_AGE + " INTEGER)");

        db.execSQL("CREATE TABLE " + TABLE_MEDICATIONS + " (" +
                COL_MED_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_MED_USER_FK + " INTEGER, " +
                COL_MED_NAME + " TEXT, " +
                COL_MED_DOSAGE + " TEXT, " +
                COL_MED_STOCK + " INTEGER)");

        db.execSQL("CREATE TABLE " + TABLE_REMINDERS + " (" +
                COL_REMINDER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_REMINDER_MED_FK + " INTEGER, " +
                COL_REMINDER_TIME + " TEXT, " +
                COL_REMINDER_STATUS + " TEXT)");

        db.execSQL("INSERT INTO " + TABLE_USERS + " (" + COL_USER_NAME + ", " + COL_USER_AGE + ") VALUES ('Default Patient', 30)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_REMINDERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MEDICATIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }


    // ADD Medicine
    public boolean addMedicine(String name, String dosage, int stock) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MED_USER_FK, 1); // Mocked to user ID 1
        values.put(COL_MED_NAME, name);
        values.put(COL_MED_DOSAGE, dosage);
        values.put(COL_MED_STOCK, stock);

        long result = db.insert(TABLE_MEDICATIONS, null, values);
        return result != -1;
    }

    // GET ALL Medicines (With Search Filter)
    public ArrayList<String> getAllMedicines(String searchQuery) {
        ArrayList<String> medicineList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT * FROM " + TABLE_MEDICATIONS;
        if (searchQuery != null && !searchQuery.isEmpty()) {
            query += " WHERE " + COL_MED_NAME + " LIKE '%" + searchQuery + "%'";
        }

        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_MED_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_MED_NAME));
                String dosage = cursor.getString(cursor.getColumnIndexOrThrow(COL_MED_DOSAGE));
                int stock = cursor.getInt(cursor.getColumnIndexOrThrow(COL_MED_STOCK));

                medicineList.add(id + " - " + name + " (" + dosage + ") | Stock: " + stock);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return medicineList;
    }

    // GET Medicine
    public Cursor getMedicine(int medId) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_MEDICATIONS + " WHERE " + COL_MED_ID + " = " + medId, null);
    }

    // UPDATE Medicine
    public boolean updateMedicine(int id, String name, String dosage, int stock) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MED_NAME, name);
        values.put(COL_MED_DOSAGE, dosage);
        values.put(COL_MED_STOCK, stock);

        int result = db.update(TABLE_MEDICATIONS, values, COL_MED_ID + " = ?", new String[]{String.valueOf(id)});
        return result > 0;
    }

    // DELETE Medicine
    public boolean deleteMedicine(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_MEDICATIONS, COL_MED_ID + " = ?", new String[]{String.valueOf(id)});
        return result > 0;
    }
}