package com.example.konekdb;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    public static MainActivity ma;
    private ArrayList<String> daftarNama;
    private ArrayList<String> daftarNo;
    private ListView listViewBiodata;
    private TextView emptyView;
    private DataHelper dbHelper;

    private SharedPreferences preferences;
    private static final String PREF_NAME = "loginPrefs";
    private static final String KEY_USERNAME = "username";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 🔑 Cek apakah user sudah login
        preferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        if (preferences.getString(KEY_USERNAME, "").isEmpty()) {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
            return;
        }

        // Floating Action Button
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, Buat.class);
            startActivity(intent);
        });

        listViewBiodata = findViewById(R.id.listView1);
        emptyView = findViewById(R.id.emptyView);
        if (emptyView != null) {
            listViewBiodata.setEmptyView(emptyView);
        }

        dbHelper = new DataHelper(this);
        RefreshList();

        // 🔽 Tambahan untuk app_icon
        ImageView appIcon = findViewById(R.id.app_icon);
        appIcon.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(MainActivity.this, v);
            popup.getMenuInflater().inflate(R.menu.popup_menu, popup.getMenu());

            popup.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == R.id.action_profile) {
                    Toast.makeText(MainActivity.this, "Buka Profil", Toast.LENGTH_SHORT).show();
                    return true;
                } else if (item.getItemId() == R.id.action_logout) {
                    SharedPreferences.Editor editor = preferences.edit();
                    editor.clear();
                    editor.apply();

                    Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();

                    Toast.makeText(MainActivity.this, "Logout berhasil", Toast.LENGTH_SHORT).show();
                    return true;
                }
                return false;
            });

            popup.show();
        });
    }

    public void RefreshList() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM biodata", null);

        daftarNama = new ArrayList<>();
        daftarNo = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                daftarNo.add(cursor.getString(0));
                daftarNama.add(cursor.getString(1));
            } while (cursor.moveToNext());
        }
        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, daftarNama);
        listViewBiodata.setAdapter(adapter);
        listViewBiodata.setSelected(true);

        listViewBiodata.setOnItemClickListener((parent, view, position, id) -> {
            final String noSelected = daftarNo.get(position);
            final String namaSelected = daftarNama.get(position);

            final CharSequence[] dialogitem = {"Lihat Biodata", "Update Biodata", "Hapus Biodata"};
            AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
            builder.setTitle("Pilihan untuk " + namaSelected);
            builder.setItems(dialogitem, (dialog, item) -> {
                if (item == 0) {
                    Intent i = new Intent(getApplicationContext(), Lihat.class);
                    i.putExtra("no", noSelected);
                    startActivity(i);
                } else if (item == 1) {
                    Intent in = new Intent(getApplicationContext(), Update.class);
                    in.putExtra("no", noSelected);
                    startActivity(in);
                } else if (item == 2) {
                    if (noSelected != null && !noSelected.isEmpty()) {
                        SQLiteDatabase db1 = dbHelper.getWritableDatabase();
                        String sql = "DELETE FROM biodata WHERE `no` = ?";
                        db1.execSQL(sql, new String[]{noSelected});
                        RefreshList();
                        Toast.makeText(MainActivity.this, "Biodata berhasil dihapus", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(MainActivity.this, "Data tidak valid", Toast.LENGTH_SHORT).show();
                    }
                }
            });
            builder.create().show();
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            SharedPreferences.Editor editor = preferences.edit();
            editor.clear();
            editor.apply();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        RefreshList();
    }
}
