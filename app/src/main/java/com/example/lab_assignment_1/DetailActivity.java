package com.example.lab_assignment_1;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Arrays;
import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private long id;
    private TextView textDetail, textRebate;
    private Spinner spinnerMonth;
    private EditText editUnit;
    private SeekBar seekRebate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        databaseHelper = new DatabaseHelper(this);
        id = getIntent().getLongExtra("id", -1);

        textDetail = findViewById(R.id.textDetail);
        textRebate = findViewById(R.id.textRebate);
        spinnerMonth = findViewById(R.id.spinnerMonth);
        editUnit = findViewById(R.id.editUnit);
        seekRebate = findViewById(R.id.seekRebate);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, MainActivity.MONTHS);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(adapter);

        seekRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                textRebate.setText("Rebate: " + progress + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        findViewById(R.id.buttonUpdate).setOnClickListener(v -> update());
        findViewById(R.id.buttonDelete).setOnClickListener(v -> confirmDelete());

        showBill();
    }

    private void showBill() {
        Cursor cursor = databaseHelper.getBill(id);
        if (!cursor.moveToFirst()) {
            cursor.close();
            finish();
            return;
        }
        String month = cursor.getString(cursor.getColumnIndexOrThrow("month"));
        int unit = cursor.getInt(cursor.getColumnIndexOrThrow("unit"));
        int rebate = cursor.getInt(cursor.getColumnIndexOrThrow("rebate"));
        double total = cursor.getDouble(cursor.getColumnIndexOrThrow("total"));
        double finalCost = cursor.getDouble(cursor.getColumnIndexOrThrow("final_cost"));
        cursor.close();

        textDetail.setText(String.format(Locale.US,
                "Month: %s\nUnits used: %d kWh\nTotal charges: RM %.2f\nRebate: %d%%\nFinal cost: RM %.2f",
                month, unit, total, rebate, finalCost));

        spinnerMonth.setSelection(Arrays.asList(MainActivity.MONTHS).indexOf(month));
        editUnit.setText(String.valueOf(unit));
        seekRebate.setProgress(rebate);
    }

    private void update() {
        if (spinnerMonth.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select a month", Toast.LENGTH_SHORT).show();
            return;
        }

        int unit;
        try {
            unit = Integer.parseInt(editUnit.getText().toString().trim());
        } catch (NumberFormatException e) {
            editUnit.setError("Please enter the units used");
            return;
        }

        if (unit < 1 || unit > 1000) {
            editUnit.setError("Units must be between 1 and 1000");
            return;
        }

        int rebate = seekRebate.getProgress();
        double total = MainActivity.calculateCharges(unit);
        double finalCost = total - (total * rebate / 100.0);

        boolean updated = databaseHelper.updateBill(id,
                spinnerMonth.getSelectedItem().toString(), unit, rebate, total, finalCost);

        Toast.makeText(this, updated ? "Record updated" : "Sorry, could not update",
                Toast.LENGTH_SHORT).show();
        showBill();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete record")
                .setMessage("Are you sure you want to delete this record?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    databaseHelper.deleteBill(id);
                    Toast.makeText(this, "Record deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}