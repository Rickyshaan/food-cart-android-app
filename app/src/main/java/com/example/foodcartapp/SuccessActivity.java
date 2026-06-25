package com.example.foodcartapp;

import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class SuccessActivity extends AppCompatActivity {
    Button downloadBillButton;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_success);

        userId = getIntent().getIntExtra("userId", 1);
        downloadBillButton = findViewById(R.id.downloadBillButton);

        downloadBillButton.setOnClickListener(v -> {
            PDFGenerator.generateBill(this, userId);
        });
    }
}
