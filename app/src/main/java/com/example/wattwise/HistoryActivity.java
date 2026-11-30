
package com.example.wattwise;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    ListView listViewBills;
    TextView txtEmpty;
    Button btnBack;

    DatabaseHelper db;

    ArrayList<String> billList = new ArrayList<>();
    ArrayList<Integer> billIds = new ArrayList<>();

    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        setTitle("Bill History");

        listViewBills = findViewById(R.id.listViewBills);
        txtEmpty = findViewById(R.id.txtEmpty);
        btnBack = findViewById(R.id.btnBack);

        db = new DatabaseHelper(this);

        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                billList
        );

        listViewBills.setAdapter(adapter);
        listViewBills.setEmptyView(txtEmpty);

        // Click record
        listViewBills.setOnItemClickListener(
                (parent, view, position, id) -> {

                    int selectedId = billIds.get(position);

                    Intent intent = new Intent(
                            HistoryActivity.this,
                            DetailActivity.class
                    );

                    intent.putExtra("bill_id", selectedId);

                    startActivity(intent);
                });

        // Back button
        btnBack.setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }

    private void loadBills() {

        billList.clear();
        billIds.clear();

        Cursor cursor = db.getAllBills();

        while (cursor.moveToNext()) {

            int id = cursor.getInt(
                    cursor.getColumnIndexOrThrow("id"));

            String month = cursor.getString(
                    cursor.getColumnIndexOrThrow("month"));

            double finalCost = cursor.getDouble(
                    cursor.getColumnIndexOrThrow("final_cost"));

            String record = month + "\n" +
                    String.format(Locale.US,
                            "RM %.2f", finalCost);

            billList.add(record);
            billIds.add(id);
        }

        cursor.close();

        adapter.notifyDataSetChanged();
    }

    @Override
    protected void onDestroy() {
        db.close();
        super.onDestroy();
    }
}
