package com.example.lab_assignment_1;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private ListView listBills;

    // Remembers the id of each row in the list
    private final ArrayList<Long> ids = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_history);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        databaseHelper = new DatabaseHelper(this);
        listBills = findViewById(R.id.listBills);
        listBills.setEmptyView(findViewById(R.id.textEmpty));

        listBills.setOnItemClickListener((parent, view, position, rowId) -> {
            Intent intent = new Intent(this, DetailActivity.class);
            intent.putExtra("id", ids.get(position));
            startActivity(intent);
        });
    }

    // Runs every time this page appears, so the list is always fresh
    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }

    private void loadBills() {
        ids.clear();
        ArrayList<String> rows = new ArrayList<>();

        Cursor cursor = databaseHelper.getAllBills();
        while (cursor.moveToNext()) {
            ids.add(cursor.getLong(cursor.getColumnIndexOrThrow("id")));
            String month = cursor.getString(cursor.getColumnIndexOrThrow("month"));
            double finalCost = cursor.getDouble(cursor.getColumnIndexOrThrow("final_cost"));
            rows.add(String.format(Locale.US, "%s  -  RM %.2f", month, finalCost));
        }
        cursor.close();

        listBills.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, rows));
    }
}