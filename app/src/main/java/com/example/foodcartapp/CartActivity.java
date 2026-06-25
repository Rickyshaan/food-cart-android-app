package com.example.foodcartapp;

import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class CartActivity extends AppCompatActivity {

    DBHelper dbHelper;
    LinearLayout cartItemsContainer;
    TextView cartTotalView;
    int userId;
    double total = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        userId = getIntent().getIntExtra("userId", 1);
        dbHelper = new DBHelper(this);
        cartItemsContainer = findViewById(R.id.cartItemsContainer);
        cartTotalView = findViewById(R.id.cartTotalText);

        showCartItems();

        findViewById(R.id.proceedPaymentBtn).setOnClickListener(v -> {
            // Save orders to DB
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            for (int id : CartData.cartQuantities.keySet()) {
                int qty = CartData.cartQuantities.get(id);
                double price = CartData.itemPrices.get(id);
                if (qty > 0) {
                    ContentValues order = new ContentValues();
                    order.put("userId", userId);
                    order.put("menuItemId", id);
                    order.put("quantity", qty);
                    order.put("total", price * qty);
                    db.insert("FoodOrder", null, order);
                }
            }

            // Proceed to bill
            Intent intent = new Intent(this, SuccessActivity.class);
            intent.putExtra("userId", userId);
            startActivity(intent);
        });
    }

    private void showCartItems() {
        LayoutInflater inflater = LayoutInflater.from(this);
        total = 0;

        for (int id : CartData.cartQuantities.keySet()) {
            int qty = CartData.cartQuantities.get(id);
            double price = CartData.itemPrices.get(id);
            if (qty > 0) {
                View row = inflater.inflate(R.layout.cart_item_row, cartItemsContainer, false);
                TextView name = row.findViewById(R.id.cartFoodName);
                TextView summary = row.findViewById(R.id.cartFoodSummary);

                name.setText("Item ID: " + id);
                summary.setText("Qty: " + qty + "  |  ₹" + (qty * price));
                total += qty * price;

                cartItemsContainer.addView(row);
            }
        }

        cartTotalView.setText("Total: ₹" + total);
    }
}
