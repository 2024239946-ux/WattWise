package com.example.wattwise;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class EditActivity extends AppCompatActivity {

    Spinner spinnerEditMonth;
    EditText editNewUnit;
    SeekBar seekEditRebate;

    TextView txtEditRebate;
    TextView txtEditTotal;
    TextView txtEditFinal;

    Button btnRecalculate, btnUpdate, btnCancel;

    DatabaseHelper db;

    int billId;
    int unit, rebate;

    String month;

    double totalCharges, finalCost;

    String[] months = {
            "January", "February", "March",
            "April", "May", "June",
            "July", "August", "September",
            "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit);
        setTitle("Edit Bill");

        spinnerEditMonth = findViewById(R.id.spinnerEditMonth);
        editNewUnit = findViewById(R.id.editNewUnit);
        seekEditRebate = findViewById(R.id.seekEditRebate);

        txtEditRebate = findViewById(R.id.txtEditRebate);
        txtEditTotal = findViewById(R.id.txtEditTotal);
        txtEditFinal = findViewById(R.id.txtEditFinal);

        btnRecalculate = findViewById(R.id.btnRecalculate);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnCancel = findViewById(R.id.btnCancel);

        db = new DatabaseHelper(this);

        billId = getIntent().getIntExtra("bill_id", -1);

        if (billId == -1) {
            Toast.makeText(this,
                    "Invalid record.",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Month spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerEditMonth.setAdapter(adapter);

        // Rebate slider
        seekEditRebate.setMax(5);

        seekEditRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar, int progress,
                            boolean fromUser) {

                        txtEditRebate.setText(
                                "Rebate: " + progress + "%");
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                });

        // Load existing record
        loadExistingBill();

        // Recalculate button
        btnRecalculate.setOnClickListener(v -> {

            if (calculateBill()) {

                Toast.makeText(this,
                        "Bill recalculated successfully!",
                        Toast.LENGTH_SHORT).show();
            }
        });

        // Update button
        btnUpdate.setOnClickListener(v -> updateBill());

        // Cancel button
        btnCancel.setOnClickListener(v -> finish());
    }

    private void loadExistingBill() {

        Cursor cursor = db.getBill(billId);

        if (cursor.moveToFirst()) {

            month = cursor.getString(
                    cursor.getColumnIndexOrThrow("month"));

            unit = cursor.getInt(
                    cursor.getColumnIndexOrThrow("unit"));

            rebate = cursor.getInt(
                    cursor.getColumnIndexOrThrow("rebate"));

            totalCharges = cursor.getDouble(
                    cursor.getColumnIndexOrThrow("total_charges"));

            finalCost = cursor.getDouble(
                    cursor.getColumnIndexOrThrow("final_cost"));

            // Select existing month
            for (int i = 0; i < months.length; i++) {

                if (months[i].equals(month)) {
                    spinnerEditMonth.setSelection(i);
                    break;
                }
            }

            editNewUnit.setText(String.valueOf(unit));

            seekEditRebate.setProgress(rebate);

            txtEditRebate.setText("Rebate: " + rebate + "%");

            txtEditTotal.setText(String.format(
                    Locale.US, "RM %.2f", totalCharges));

            txtEditFinal.setText(String.format(
                    Locale.US, "RM %.2f", finalCost));

        } else {

            Toast.makeText(this,
                    "Record not found.",
                    Toast.LENGTH_SHORT).show();

            finish();
        }

        cursor.close();
    }

    private boolean calculateBill() {

        String input = editNewUnit.getText()
                .toString().trim();

        if (input.isEmpty()) {

            editNewUnit.setError(
                    "Please enter electricity usage");

            editNewUnit.requestFocus();

            return false;
        }

        try {

            unit = Integer.parseInt(input);

        } catch (NumberFormatException e) {

            editNewUnit.setError("Invalid number");

            return false;
        }

        if (unit < 1 || unit > 1000) {

            editNewUnit.setError(
                    "Unit must be between 1 and 1000");

            editNewUnit.requestFocus();

            return false;
        }

        month = spinnerEditMonth
                .getSelectedItem().toString();

        rebate = seekEditRebate.getProgress();

        // Calculate electricity charges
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

        finalCost = totalCharges
                - (totalCharges * rebate / 100.0);

        txtEditTotal.setText(String.format(
                Locale.US, "RM %.2f", totalCharges));

        txtEditFinal.setText(String.format(
                Locale.US, "RM %.2f", finalCost));

        return true;
    }

    private void updateBill() {

        // Recalculate before saving
        if (!calculateBill()) {
            return;
        }

        boolean updated = db.updateBill(
                billId,
                month,
                unit,
                rebate,
                totalCharges,
                finalCost
        );

        if (updated) {

            Toast.makeText(this,
                    "Record updated successfully!",
                    Toast.LENGTH_SHORT).show();

            finish();

        } else {

            Toast.makeText(this,
                    "Failed to update record.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        db.close();
        super.onDestroy();
    }
}
