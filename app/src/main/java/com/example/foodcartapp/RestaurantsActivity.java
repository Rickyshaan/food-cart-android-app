package com.example.foodcartapp;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class RestaurantsActivity extends AppCompatActivity {

    DBHelper dbHelper;
    LinearLayout restaurantContainer;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_restaurants);

        dbHelper = new DBHelper(this);
        restaurantContainer = findViewById(R.id.restaurantContainer);
        userId = getIntent().getIntExtra("userId", 1);

        insertSampleRestaurants();
        showRestaurants();
    }

    private void insertSampleRestaurants() {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM Restaurant", null);
        if (cursor.moveToFirst() && cursor.getInt(0) > 0) {
            cursor.close();
            return;
        }
        cursor.close();

        String[][] data = {
                {"KFC", "1st Floor"},
                {"Domino's Pizza", "2nd Floor"},
                {"Barbeque Nation", "3rd Floor"},
                {"Subway", "Ground Floor"},
                {"Biryani Blues", "2nd Floor"},
                {"Sankalp", "3rd Floor"},
                {"Burger King", "1st Floor"},
                {"Saravana Bhavan", "Ground Floor"},
                {"Cream Stone", "2nd Floor"},
                {"Faasos", "1st Floor"}
        };

        for (String[] row : data) {
            ContentValues values = new ContentValues();
            values.put("name", row[0]);
            values.put("location", row[1]);
            db.insert("Restaurant", null, values);
        }
    }

    private void showRestaurants() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM Restaurant", null);

        LayoutInflater inflater = LayoutInflater.from(this);

        while (cursor.moveToNext()) {
            int id = cursor.getInt(0);
            String name = cursor.getString(1);
            String location = cursor.getString(2);

            View view = inflater.inflate(R.layout.restaurant_item, restaurantContainer, false);

            TextView nameView = view.findViewById(R.id.restaurantName);
            TextView locationView = view.findViewById(R.id.restaurantLocation);
            ImageView logoView = view.findViewById(R.id.restaurantLogo);

            nameView.setText(name);
            locationView.setText(location);

            String drawableName = name.toLowerCase().replaceAll("[^a-z]", "");
            int drawableId = getResources().getIdentifier(drawableName, "drawable", getPackageName());
            if (drawableId != 0) {
                Drawable logo = ContextCompat.getDrawable(this, drawableId);
                logoView.setImageDrawable(logo);
            }

            view.setOnClickListener(v -> {
                Intent intent = new Intent(this, MenuActivity.class);
                intent.putExtra("restaurantId", id);
                intent.putExtra("userId", userId);
                startActivity(intent);
            });

            restaurantContainer.addView(view);
        }

        cursor.close();
    }
}
