package com.example.foodcartapp;

import android.content.Context;
import android.graphics.*;
import android.graphics.pdf.PdfDocument;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

public class PDFGenerator {

    public static void generateBill(Context context, int userId) {
        DBHelper dbHelper = new DBHelper(context);
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery("SELECT MenuItem.name, FoodOrder.quantity, FoodOrder.total " +
                "FROM FoodOrder JOIN MenuItem ON FoodOrder.menuItemId = MenuItem.id " +
                "WHERE FoodOrder.userId = ?", new String[]{String.valueOf(userId)});

        PdfDocument document = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(300, 600, 1).create();
        PdfDocument.Page page = document.startPage(pageInfo);
        Canvas canvas = page.getCanvas();
        Paint paint = new Paint();
        paint.setTextSize(12);

        int y = 30;
        canvas.drawText("Food Cart Bill", 80, y, paint);
        y += 30;

        while (cursor.moveToNext()) {
            canvas.drawText("Item: " + cursor.getString(0), 10, y, paint); y += 20;
            canvas.drawText("Qty: " + cursor.getInt(1) + " | ₹" + cursor.getDouble(2), 10, y, paint); y += 30;
        }

        cursor.close();
        document.finishPage(page);

        File file = new File(context.getExternalFilesDir(null), "FoodCartBill.pdf");
        try {
            document.writeTo(new FileOutputStream(file));
            Toast.makeText(context, "Bill saved at: " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            e.printStackTrace();
        }
        document.close();
    }
}
