package com.example.konekdb;

import android.database.sqlite.SQLiteDatabase;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.Menu;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class Buat extends AppCompatActivity {
    DataHelper dbHelper;
    Button ton1, ton2;
    EditText text1, text2, text3, text4, text5, text6, text7;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_buat);

        dbHelper = new DataHelper(this);

        text1 = findViewById(R.id.editText1); // no
        text2 = findViewById(R.id.editText2); // nama
        text3 = findViewById(R.id.editText3); // tgl
        text4 = findViewById(R.id.editText4); // jk
        text5 = findViewById(R.id.editText5); // alamat
        text6 = findViewById(R.id.editText6); // hobi
        text7 = findViewById(R.id.editText7); // keahlian

        ton1 = findViewById(R.id.button1); // simpan
        ton2 = findViewById(R.id.button2); // back

        // Tombol Simpan
        ton1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View arg0) {
                String no = text1.getText().toString().trim();
                String nama = text2.getText().toString().trim();
                String tgl = text3.getText().toString().trim();
                String jk = text4.getText().toString().trim();
                String alamat = text5.getText().toString().trim();
                String hobi = text6.getText().toString().trim();
                String keahlian = text7.getText().toString().trim();

                // Validasi input sederhana
                if (no.isEmpty() || nama.isEmpty()) {
                    Toast.makeText(getApplicationContext(),
                            "Nomor absen dan Nama wajib diisi!", Toast.LENGTH_LONG).show();
                    return;
                }

                try {
                    SQLiteDatabase db = dbHelper.getWritableDatabase();
                    String sql = "INSERT INTO biodata(no, nama, tgl, jk, alamat, hobi, keahlian) VALUES('" +
                            no + "','" +
                            nama + "','" +
                            tgl + "','" +
                            jk + "','" +
                            alamat + "','" +
                            hobi + "','" +
                            keahlian + "')";
                    db.execSQL(sql);

                    Toast.makeText(getApplicationContext(),
                            "Data berhasil disimpan", Toast.LENGTH_LONG).show();

                    // refresh list di MainActivity
                    if (MainActivity.ma != null) {
                        MainActivity.ma.RefreshList();
                    }

                    finish(); // tutup activity setelah simpan
                } catch (Exception e) {
                    Toast.makeText(getApplicationContext(),
                            "Gagal simpan: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });

        // Tombol Back
        ton2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View arg0) {
                finish();
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }
}
