package com.example.wattwise;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.graphics.Paint;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    TextView txtWebsite;
    Button btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        setTitle("About WattWise");

        txtWebsite = findViewById(R.id.txtWebsite);
        btnBack = findViewById(R.id.btnBack);

        // Underline website link
        txtWebsite.setPaintFlags(
                txtWebsite.getPaintFlags()
                        | Paint.UNDERLINE_TEXT_FLAG
        );

        // Open GitHub website
        txtWebsite.setOnClickListener(v -> {

            String url = "https://github.com/2024239946-ux/WattWise";

            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(url)
            );

            try {

                startActivity(intent);

            } catch (Exception e) {

                Toast.makeText(this,
                        "Unable to open website.",
                        Toast.LENGTH_SHORT).show();
            }
        });

        // Back button
        btnBack.setOnClickListener(v -> finish());
    }
}
