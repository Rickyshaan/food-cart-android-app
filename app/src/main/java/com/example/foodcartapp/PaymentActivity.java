package com.example.foodcartapp;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class PaymentActivity extends AppCompatActivity {
    TextView totalText;
    Button payButton;
    DBHelper dbHelper;
    int userId;
    double totalAmount = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        userId = getIntent().getIntExtra("userId", 1);
        dbHelper = new DBHelper(this);

        totalText = findViewById(R.id.totalText);
        payButton = findViewById(R.id.payButton);

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(total) FROM FoodOrder WHERE userId = ?", new String[]{String.valueOf(userId)});
        if (cursor.moveToFirst()) {
            totalAmount = cursor.getDouble(0);
        }
        cursor.close();

        totalText.setText("Total: ₹" + totalAmount);

        payButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, SuccessActivity.class);
            intent.putExtra("userId", userId);
            startActivity(intent);
        });
    }
}
