package com.example.wattwise;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText editUnit;
    SeekBar seekRebate;
    TextView txtRebate, txtTotal, txtFinal;
    Button btnCalculate, btnSave, btnHistory, btnAbout;

    int rebate = 0;
    int unit;
    double totalCharges, finalCost;
    String month;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setTitle("WattWise");
        db = new DatabaseHelper(this);

        // Connect Java with XML components
        spinnerMonth = findViewById(R.id.spinnerMonth);
        editUnit = findViewById(R.id.editUnit);
        seekRebate = findViewById(R.id.seekRebate);
        txtRebate = findViewById(R.id.txtRebate);
        txtTotal = findViewById(R.id.txtTotal);
        txtFinal = findViewById(R.id.txtFinal);

        btnCalculate = findViewById(R.id.btnCalculate);
        btnSave = findViewById(R.id.btnSave);
        btnHistory = findViewById(R.id.btnHistory);
        btnAbout = findViewById(R.id.btnAbout);

        // Month selection
        String[] months = {
                "Select Month",
                "January",
                "February",
                "March",
                "April",
                "May",
                "June",
                "July",
                "August",
                "September",
                "October",
                "November",
                "December"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerMonth.setAdapter(adapter);

        // Rebate slider
        seekRebate.setMax(5);

        seekRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar, int progress, boolean fromUser) {

                        rebate = progress;
                        txtRebate.setText("Rebate: " + rebate + "%");
                        btnSave.setEnabled(false);
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                });

        // Calculate button
        btnCalculate.setOnClickListener(v -> calculateBill());

        /// Save button
        btnSave.setOnClickListener(v -> saveBill());

        // History button
        btnHistory.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    HistoryActivity.class
            );

            startActivity(intent);
        });

        // About button
        btnAbout.setOnClickListener(v -> {

            Intent intent = new Intent(
                    MainActivity.this,
                    AboutActivity.class
            );

            startActivity(intent);
        });
    }

    private void calculateBill() {

        btnSave.setEnabled(false);

        // Validate month
        if (spinnerMonth.getSelectedItemPosition() == 0) {
            Toast.makeText(this,
                    "Please select a month.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        month = spinnerMonth.getSelectedItem().toString();

        // Validate empty input
        String input = editUnit.getText().toString().trim();

        if (input.isEmpty()) {
            editUnit.setError("Please enter electricity usage");
            editUnit.requestFocus();
            return;
        }

        // Convert input into integer
        try {
            unit = Integer.parseInt(input);
        } catch (NumberFormatException e) {
            editUnit.setError("Please enter a valid number");
            return;
        }

        // Validate unit range
        if (unit < 1 || unit > 1000) {
            editUnit.setError("Unit must be between 1 and 1000");
            editUnit.requestFocus();
            return;
        }

        // Electricity charges calculation
        if (unit <= 200) {

            totalCharges = unit * 0.218;

        } else if (unit <= 300) {

            totalCharges = (200 * 0.218)
                    + ((unit - 200) * 0.334);

        } else if (unit <= 600) {

            totalCharges = (200 * 0.218)
                    + (100 * 0.334)
                    + ((unit - 300) * 0.516);

        } else {

            totalCharges = (200 * 0.218)
                    + (100 * 0.334)
                    + (300 * 0.516)
                    + ((unit - 600) * 0.546);
        }

        // Calculate final cost after rebate
        finalCost = totalCharges
                - (totalCharges * rebate / 100.0);

        // Display results
        txtTotal.setText(String.format(
                Locale.US, "RM %.2f", totalCharges));

        txtFinal.setText(String.format(
                Locale.US, "RM %.2f", finalCost));

        btnSave.setEnabled(true);

        Toast.makeText(this,
                "Bill calculated successfully!",
                Toast.LENGTH_SHORT).show();
    }
    private void saveBill() {

        // Ensure inputs still match the calculated result
        if (!spinnerMonth.getSelectedItem().toString().equals(month)
                || !editUnit.getText().toString().trim()
                .equals(String.valueOf(unit))
                || seekRebate.getProgress() != rebate) {

            Toast.makeText(this,
                    "Please calculate the bill again.",
                    Toast.LENGTH_SHORT).show();

            btnSave.setEnabled(false);
            return;
        }

        boolean inserted = db.insertBill(
                month,
                unit,
                rebate,
                totalCharges,
                finalCost
        );

        if (inserted) {

            Toast.makeText(this,
                    "Bill saved successfully!",
                    Toast.LENGTH_SHORT).show();

            btnSave.setEnabled(false);

        } else {

            Toast.makeText(this,
                    "Failed to save bill.",
                    Toast.LENGTH_SHORT).show();
        }
    }
}
