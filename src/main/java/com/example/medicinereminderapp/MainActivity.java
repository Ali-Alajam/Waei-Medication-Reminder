package com.example.medicinereminderapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private ListView lvMedicines;
    private EditText etSearch;
    private Button btnSearch, btnAddNew, btnViewProfile;
    private ArrayList<String> medicineList;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        lvMedicines = findViewById(R.id.lvMedicines);
        etSearch = findViewById(R.id.etSearch);
        btnSearch = findViewById(R.id.btnSearch);
        btnAddNew = findViewById(R.id.btnAddNew);
        btnViewProfile = findViewById(R.id.btnViewProfile);

        loadMedicines("");


        btnSearch.setOnClickListener(v -> loadMedicines(etSearch.getText().toString().trim()));

        btnAddNew.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditActivity.class);
            startActivity(intent);
        });

        btnViewProfile.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, UserActivity.class);
            startActivity(intent);
        });

        lvMedicines.setOnItemClickListener((parent, view, position, id) -> {
            String selectedItem = medicineList.get(position);
            String medIdStr = selectedItem.split(" - ")[0];

            Intent intent = new Intent(MainActivity.this, AddEditActivity.class);
            intent.putExtra("MED_ID", Integer.parseInt(medIdStr));
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMedicines("");
    }

    private void loadMedicines(String query) {
        medicineList = dbHelper.getAllMedicines(query);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, medicineList);
        lvMedicines.setAdapter(adapter);
    }
}