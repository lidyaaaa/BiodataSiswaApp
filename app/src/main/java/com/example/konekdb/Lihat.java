package com.example.konekdb;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

public class Lihat extends AppCompatActivity {
    protected Cursor cursor;
    DataHelper dbHelper;
    Button ton2;
    TextView text1, text2, text3, text4, text5, text6, text7;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lihat);

        dbHelper = new DataHelper(this);

        text1 = findViewById(R.id.textViewliat1);
        text2 = findViewById(R.id.textViewliat2);
        text3 = findViewById(R.id.textViewliat3);
        text4 = findViewById(R.id.textViewliat4);
        text5 = findViewById(R.id.textViewliat5);
        text6 = findViewById(R.id.textViewliat6);
        text7 = findViewById(R.id.textViewliat7);

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        cursor = db.rawQuery("SELECT * FROM biodata WHERE no = '" +
                getIntent().getStringExtra("no") + "'", null);

        if (cursor.moveToFirst()) {
            text1.setText(cursor.getString(0));
            text2.setText(cursor.getString(1));
            text3.setText(cursor.getString(2));
            text4.setText(cursor.getString(3));
            text5.setText(cursor.getString(4));
            text6.setText(cursor.getString(5));
            text7.setText(cursor.getString(6));
        }

        ton2 = findViewById(R.id.button1);
        ton2.setOnClickListener(v -> finish());
    }
}
