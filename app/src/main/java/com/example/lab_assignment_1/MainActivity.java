package com.example.lab_assignment_1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    static final String[] MONTHS = {"Select month", "January", "February", "March", "April", "May",
            "June", "July", "August", "September", "October", "November", "December"};

    private Spinner spinnerMonth;
    private EditText editUnit;
    private SeekBar seekRebate;
    private TextView textRebate, textTotal, textFinal;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        databaseHelper = new DatabaseHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        editUnit = findViewById(R.id.editUnit);
        seekRebate = findViewById(R.id.seekRebate);
        textRebate = findViewById(R.id.textRebate);
        textTotal = findViewById(R.id.textTotal);
        textFinal = findViewById(R.id.textFinal);
        Button buttonCalculate = findViewById(R.id.buttonCalculate);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, MONTHS);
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

        buttonCalculate.setOnClickListener(v -> calculate());

        findViewById(R.id.buttonHistory).setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));

        findViewById(R.id.buttonAbout).setOnClickListener(v ->
                startActivity(new Intent(this, AboutActivity.class)));
    }

    private void calculate() {
        // Clear old results so they are never shown with invalid input
        textTotal.setText("Total charges: -");
        textFinal.setText("Final cost: -");

        if (spinnerMonth.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Please select a month", Toast.LENGTH_SHORT).show();
            return;
        }

        String input = editUnit.getText().toString().trim();
        if (input.isEmpty()) {
            showUnitError("Please enter the units used");
            return;
        }

        int unit;
        try {
            unit = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            showUnitError("Enter a whole number");
            return;
        }

        if (unit < 1 || unit > 1000) {
            showUnitError("Units must be between 1 and 1000");
            return;
        }

        double total = calculateCharges(unit);
        double finalCost = total - (total * seekRebate.getProgress() / 100.0);

        textTotal.setText(String.format(Locale.US, "Total charges: RM %.2f", total));
        textFinal.setText(String.format(Locale.US, "Final cost: RM %.2f", finalCost));

        // Save everything into the database
        String month = spinnerMonth.getSelectedItem().toString();
        boolean saved = databaseHelper.addBill(month, unit, seekRebate.getProgress(), total, finalCost);

        String message = saved
                ? "Saved! Total records: " + databaseHelper.countBills()
                : "Sorry, could not save";
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void showUnitError(String message) {
        editUnit.setError(message);
        editUnit.requestFocus();
    }

    static double calculateCharges(int unit) {
        if (unit <= 200) {
            return unit * 0.218;
        } else if (unit <= 300) {
            return 200 * 0.218 + (unit - 200) * 0.334;
        } else if (unit <= 600) {
            return 200 * 0.218 + 100 * 0.334 + (unit - 300) * 0.516;
        } else {
            return 200 * 0.218 + 100 * 0.334 + 300 * 0.516 + (unit - 600) * 0.546;
        }
    }
}