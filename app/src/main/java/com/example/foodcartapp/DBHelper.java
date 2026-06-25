package com.example.foodcartapp;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {
    public static final String DB_NAME = "FoodCart.db";
    public static final int DB_VERSION = 1;

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE User (id INTEGER PRIMARY KEY AUTOINCREMENT, email TEXT, password TEXT)");
        db.execSQL("CREATE TABLE Restaurant (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, location TEXT)");
        db.execSQL("CREATE TABLE MenuItem (id INTEGER PRIMARY KEY AUTOINCREMENT, restaurantId INTEGER, name TEXT, price REAL)");
        db.execSQL("CREATE TABLE FoodOrder (id INTEGER PRIMARY KEY AUTOINCREMENT, userId INTEGER, menuItemId INTEGER, quantity INTEGER, total REAL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS User");
        db.execSQL("DROP TABLE IF EXISTS Restaurant");
        db.execSQL("DROP TABLE IF EXISTS MenuItem");
        db.execSQL("DROP TABLE IF EXISTS FoodOrder");
        onCreate(db);
    }
}
