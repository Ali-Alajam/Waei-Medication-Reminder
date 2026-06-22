package com.example.medicinereminderapp;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class UserActivity extends AppCompatActivity {

    private TextView tvProfileName, tvProfileAge;
    private Button btnBack;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);

        dbHelper = new DatabaseHelper(this);
        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileAge = findViewById(R.id.tvProfileAge);
        btnBack = findViewById(R.id.btnBack);

        loadUserData();

        btnBack.setOnClickListener(v -> finish());
    }

    private void loadUserData() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_USERS + " WHERE " + DatabaseHelper.COL_USER_ID + " = 1", null);

        if (cursor != null && cursor.moveToFirst()) {
            String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_NAME));
            int age = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_USER_AGE));

            tvProfileName.setText("Patient Profile Name: " + name);
            tvProfileAge.setText("Patient Age: " + age + " years old");
            cursor.close();
        }
    }
}