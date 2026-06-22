package com.example.medicinereminderapp;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AddEditActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private EditText etMedName, etDosage, etStock;
    private Button btnSave, btnDelete;
    private TextView tvFormTitle;
    private int selectedMedId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);

        dbHelper = new DatabaseHelper(this);
        tvFormTitle = findViewById(R.id.tvFormTitle);
        etMedName = findViewById(R.id.etMedName);
        etDosage = findViewById(R.id.etDosage);
        etStock = findViewById(R.id.etStock);
        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);

        if (getIntent().hasExtra("MED_ID")) {
            selectedMedId = getIntent().getIntExtra("MED_ID", -1);
            tvFormTitle.setText("Edit Medicine Records");
            btnDelete.setVisibility(View.VISIBLE);
            loadMedicineDetails(selectedMedId);
        }

        btnSave.setOnClickListener(v -> {
            String name = etMedName.getText().toString().trim();
            String dosage = etDosage.getText().toString().trim();
            String stockStr = etStock.getText().toString().trim();

            if (name.isEmpty() || dosage.isEmpty() || stockStr.isEmpty()) {
                Toast.makeText(this, "Please fill out all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            int stock = Integer.parseInt(stockStr);

            if (selectedMedId == -1) {
                if (dbHelper.addMedicine(name, dosage, stock)) {
                    Toast.makeText(this, "Medicine Added Successfully", Toast.LENGTH_SHORT).show();
                    finish();
                }
            } else {
                if (dbHelper.updateMedicine(selectedMedId, name, dosage, stock)) {
                    Toast.makeText(this, "Medicine Updated Successfully", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }
        });

        btnDelete.setOnClickListener(v -> {
            if (dbHelper.deleteMedicine(selectedMedId)) {
                Toast.makeText(this, "Medicine Deleted Successfully", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void loadMedicineDetails(int id) {
        Cursor cursor = dbHelper.getMedicine(id);
        if (cursor != null && cursor.moveToFirst()) {
            etMedName.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MED_NAME)));
            etDosage.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MED_DOSAGE)));
            etStock.setText(String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MED_STOCK))));
            cursor.close();
        }
    }
}