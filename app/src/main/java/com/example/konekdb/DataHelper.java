package com.example.konekdb;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteStatement;
import android.util.Log;

import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

public class DataHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "biodatadiri.db";
    private static final int DATABASE_VERSION = 4; // naikin versi biar DB ke-reset

    public DataHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // --- Tabel biodata ---
        String sqlBiodata = "CREATE TABLE biodata(" +
                "no INTEGER PRIMARY KEY, " +
                "nama TEXT, " +
                "tgl TEXT, " +
                "jk TEXT, " +
                "alamat TEXT, " +
                "hobi TEXT, " +
                "keahlian TEXT);";
        db.execSQL(sqlBiodata);
        Log.d("DataHelper", "onCreate: " + sqlBiodata);

        // --- Isi data awal biodata (optional) ---
        String[][] dataAwal = {
                {"1", "Muhammad Fathurrahman Wahid", "2008-12-18", "Laki-laki", "Jakarta Pusat", "Ngoding", "Android Developer"},
                {"2", "Maulidya Miftahul Agni", "2009-03-18", "Perempuan", "Jakarta Utara", "Membaca Novel", "Design UI/UX"},
                {"3", "Haura Zahirah", "2008-10-19", "Perempuan", "Jakarta Utara", "Menonton Film", "Data Science"},
                {"4", "Sahda Farras", "2008-08-28", "Perempuan", "Jakarta Pusat", "Dance", "AI & Machine Learning"},
                {"5", "Selly Meliyanti", "2008-07-03", "Perempuan", "Jakarta Utara", "Olahraga", "Data Analyst"},
                {"6", "Thyas Putri Khadijah", "2008-09-15", "Perempuan", "Jakarta Utara", "Fotografi", "UI/UX Research"},
                {"7", "Carissa Shaqib Abdullah", "2008-06-20", "Perempuan", "Jakarta Utara", "Menggambar/Melukis", "Melukis"}
        };

        for (String[] row : dataAwal) {
            // Periksa apakah data sudah ada sebelum memasukkan data
            Cursor cursor = db.rawQuery("SELECT * FROM biodata WHERE `no` = ?", new String[]{row[0]});
            if (cursor.getCount() == 0) {
                // Insert if not exists
                String insertSQL = "INSERT INTO biodata (`no`, nama, tgl, jk, alamat, hobi, keahlian) VALUES (?, ?, ?, ?, ?, ?, ?)";
                SQLiteStatement statement = db.compileStatement(insertSQL);
                statement.bindString(1, row[0]);
                statement.bindString(2, row[1]);
                statement.bindString(3, row[2]);
                statement.bindString(4, row[3]);
                statement.bindString(5, row[4]);
                statement.bindString(6, row[5]);
                statement.bindString(7, row[6]);
                statement.execute();
            }
            cursor.close();
        }

        // --- Tabel users untuk login/register ---
        String sqlUsers = "CREATE TABLE users(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT UNIQUE, " +
                "password TEXT);";
        db.execSQL(sqlUsers);
        Log.d("DataHelper", "onCreate: " + sqlUsers);

        // User default biar bisa langsung login
        String defaultPassword = hashPassword("1234");  // Hash password
        db.execSQL("INSERT INTO users (username, password) VALUES ('admin', ?)", new String[]{defaultPassword});
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Hapus tabel lama jika ada
        db.execSQL("DROP TABLE IF EXISTS biodata");
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }

    // Fungsi untuk hashing password menggunakan SHA-256
    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hash);
        } catch (Exception e) {
            Log.e("DataHelper", "Error hashing password", e);
            return null;
        }
    }

    // Mengubah byte[] menjadi hexadecimal string
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
