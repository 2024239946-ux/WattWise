package com.example.wattwise;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    TextView txtDetailMonth, txtDetailUnit;
    TextView txtDetailTotal, txtDetailRebate;
    TextView txtDetailFinal;

    Button btnEdit, btnDelete, btnBack;

    DatabaseHelper db;

    int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);
        setTitle("Bill Details");

        txtDetailMonth = findViewById(R.id.txtDetailMonth);
        txtDetailUnit = findViewById(R.id.txtDetailUnit);
        txtDetailTotal = findViewById(R.id.txtDetailTotal);
        txtDetailRebate = findViewById(R.id.txtDetailRebate);
        txtDetailFinal = findViewById(R.id.txtDetailFinal);

        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);
        btnBack = findViewById(R.id.btnBack);

        db = new DatabaseHelper(this);

        // Receive selected record ID
        billId = getIntent().getIntExtra("bill_id", -1);

        if (billId == -1) {
            Toast.makeText(this,
                    "Invalid record.",
                    Toast.LENGTH_SHORT).show();

            finish();
            return;
        }

        /// Edit button
        btnEdit.setOnClickListener(v -> {

            Intent intent = new Intent(
                    DetailActivity.this,
                    EditActivity.class
            );

            intent.putExtra("bill_id", billId);

            startActivity(intent);
        });

        // Delete button
        btnDelete.setOnClickListener(v -> deleteBill());

        // Back button
        btnBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (billId != -1) {
            loadBillDetails();
        }
    }

    private void loadBillDetails() {

        Cursor cursor = db.getBill(billId);

        if (cursor.moveToFirst()) {

            String month = cursor.getString(
                    cursor.getColumnIndexOrThrow("month"));

            int unit = cursor.getInt(
                    cursor.getColumnIndexOrThrow("unit"));

            int rebate = cursor.getInt(
                    cursor.getColumnIndexOrThrow("rebate"));

            double totalCharges = cursor.getDouble(
                    cursor.getColumnIndexOrThrow("total_charges"));

            double finalCost = cursor.getDouble(
                    cursor.getColumnIndexOrThrow("final_cost"));

            txtDetailMonth.setText(month);

            txtDetailUnit.setText(unit + " kWh");

            txtDetailRebate.setText(rebate + "%");

            txtDetailTotal.setText(String.format(
                    Locale.US, "RM %.2f", totalCharges));

            txtDetailFinal.setText(String.format(
                    Locale.US, "RM %.2f", finalCost));

        } else {

            Toast.makeText(this,
                    "Record not found.",
                    Toast.LENGTH_SHORT).show();

            finish();
        }

        cursor.close();
    }

    private void deleteBill() {

        new AlertDialog.Builder(this)
                .setTitle("Delete Record")
                .setMessage("Are you sure you want to delete this bill?")
                .setPositiveButton("Delete", (dialog, which) -> {

                    boolean deleted = db.deleteBill(billId);

                    if (deleted) {

                        Toast.makeText(this,
                                "Record deleted successfully!",
                                Toast.LENGTH_SHORT).show();

                        finish();

                    } else {

                        Toast.makeText(this,
                                "Failed to delete record.",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        db.close();
        super.onDestroy();
    }
}
