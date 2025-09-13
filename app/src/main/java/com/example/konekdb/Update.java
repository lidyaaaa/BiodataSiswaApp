package com.example.konekdb;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.Menu;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class Update extends AppCompatActivity {

    protected Cursor cursor;
    DataHelper dbHelper;
    Button ton1, ton2;
    EditText text1, text2, text3, text4, text5, text6, text7;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update);

        dbHelper = new DataHelper(this);

        // Ambil dari layout (ID sama kayak punyamu)
        text1 = findViewById(R.id.editTextup1); // no
        text2 = findViewById(R.id.editTextup2); // nama
        text3 = findViewById(R.id.editTextup3); // tgl
        text4 = findViewById(R.id.editTextup4); // jk
        text5 = findViewById(R.id.editTextup5); // alamat
        text6 = findViewById(R.id.editTextup6); // hobi
        text7 = findViewById(R.id.editTextup7); // keahlian

        ton1 = findViewById(R.id.button1); // tombol update
        ton2 = findViewById(R.id.button2); // tombol batal

        // Ambil "no" dari intent
        String no = getIntent().getStringExtra("no");

        // Ambil data dari DB berdasarkan no
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        cursor = db.rawQuery("SELECT * FROM biodata WHERE `no` = ?", new String[]{no});


        if (cursor.moveToFirst()) {
            text1.setText(cursor.getString(0)); // no
            text2.setText(cursor.getString(1)); // nama
            text3.setText(cursor.getString(2)); // tgl
            text4.setText(cursor.getString(3)); // jk
            text5.setText(cursor.getString(4)); // alamat
            text6.setText(cursor.getString(5)); // hobi
            text7.setText(cursor.getString(6)); // keahlian
        }
        cursor.close();

        // Tombol update
        ton1.setOnClickListener(v -> {
            SQLiteDatabase db1 = dbHelper.getWritableDatabase();
            db1.execSQL("UPDATE biodata SET nama=?, tgl=?, jk=?, alamat=?, hobi=?, keahlian=? WHERE `no`=?",
                    new String[]{
                            text2.getText().toString(),
                            text3.getText().toString(),
                            text4.getText().toString(),
                            text5.getText().toString(),
                            text6.getText().toString(),
                            text7.getText().toString(),
                            text1.getText().toString() // pakai no
                    });

            Toast.makeText(getApplicationContext(), "Berhasil update data", Toast.LENGTH_LONG).show();
            finish(); // balik ke MainActivity (otomatis refresh di onResume)
        });

        // Tombol batal
        ton2.setOnClickListener(v -> finish());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }
}
