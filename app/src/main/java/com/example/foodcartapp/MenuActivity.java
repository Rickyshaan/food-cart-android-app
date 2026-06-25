package com.example.foodcartapp;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import java.util.HashMap;

public class MenuActivity extends AppCompatActivity {

    DBHelper dbHelper;
    LinearLayout menuContainer;
    TextView cartTotalText;
    int restaurantId, userId;
    double totalCartValue = 0.0;

    HashMap<Integer, Integer> cartQuantities = new HashMap<>();
    HashMap<Integer, Double> itemPrices = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        restaurantId = getIntent().getIntExtra("restaurantId", 1);
        userId = getIntent().getIntExtra("userId", 1);

        dbHelper = new DBHelper(this);
        menuContainer = findViewById(R.id.menuContainer);
        cartTotalText = findViewById(R.id.cartTotalText);

        insertUniqueMenuItems();
        showMenuItems();

        findViewById(R.id.viewCartBtn).setOnClickListener(v -> {
            Intent intent = new Intent(this, CartActivity.class);
            intent.putExtra("userId", userId);

            // Pass cart data to CartActivity
            CartData.cartQuantities = cartQuantities;
            CartData.itemPrices = itemPrices;

            startActivity(intent);
        });
    }

    private void insertUniqueMenuItems() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM MenuItem", null);
        if (cursor.moveToFirst() && cursor.getInt(0) > 25) {
            cursor.close();
            return;
        }
        cursor.close();

        Object[][] items = {
                {1, "Zinger Burger", 199},
                {1, "Spicy Chicken Wings", 249},
                {2, "Cheese Pizza", 299},
                {2, "Veggie Supreme", 269},
                {3, "BBQ Paneer Tikka", 220},
                {4, "Italian Sub", 189},
                {5, "Hyderabadi Biryani", 229},
                {6, "Butter Dosa", 119},
                {7, "Whopper Veg", 169},
                {8, "Mini South Meal", 139},
                {9, "Oreo Shake", 120},
                {10, "Kathi Roll", 150}
        };

        for (Object[] item : items) {
            ContentValues values = new ContentValues();
            values.put("restaurantId", (int) item[0]);
            values.put("name", (String) item[1]);
            values.put("price", (double) (int) item[2]);
            db.insert("MenuItem", null, values);
        }
    }

    private void showMenuItems() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM MenuItem WHERE restaurantId = ?",
                new String[]{String.valueOf(restaurantId)});

        LayoutInflater inflater = LayoutInflater.from(this);

        while (cursor.moveToNext()) {
            int id = cursor.getInt(0);
            String name = cursor.getString(2);
            double price = cursor.getDouble(3);

            itemPrices.put(id, price);
            cartQuantities.put(id, 0);

            View view = inflater.inflate(R.layout.menu_item, menuContainer, false);

            TextView foodName = view.findViewById(R.id.foodName);
            TextView foodPrice = view.findViewById(R.id.foodPrice);
            ImageView foodImage = view.findViewById(R.id.foodImage);
            Button plusBtn = view.findViewById(R.id.plusBtn);
            Button minusBtn = view.findViewById(R.id.minusBtn);
            TextView quantityText = view.findViewById(R.id.quantityText);

            foodName.setText(name);
            foodPrice.setText("₹" + price);
            foodImage.setImageDrawable(ContextCompat.getDrawable(this, android.R.drawable.ic_menu_gallery));

            plusBtn.setOnClickListener(v -> {
                int qty = cartQuantities.get(id) + 1;
                cartQuantities.put(id, qty);
                quantityText.setText(String.valueOf(qty));
                updateCartTotal();
            });

            minusBtn.setOnClickListener(v -> {
                int current = cartQuantities.get(id);
                if (current > 0) {
                    cartQuantities.put(id, current - 1);
                    quantityText.setText(String.valueOf(current - 1));
                    updateCartTotal();
                }
            });

            menuContainer.addView(view);
        }

        cursor.close();
    }

    private void updateCartTotal() {
        double total = 0;
        for (int id : cartQuantities.keySet()) {
            total += cartQuantities.get(id) * itemPrices.get(id);
        }
        totalCartValue = total;
        cartTotalText.setText("Total: ₹" + total);
    }
}
