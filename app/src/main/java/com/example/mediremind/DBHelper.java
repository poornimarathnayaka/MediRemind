package com.example.mediremind;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DBHelper extends SQLiteOpenHelper {

    public DBHelper(Context c) { super(c, "medi.db", null, 2); }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE medicine(id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT, dosage TEXT, hour INTEGER, minute INTEGER)");
        db.execSQL("CREATE TABLE history(id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "med_id INTEGER, name TEXT, taken_at TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int o, int n) {
        db.execSQL("DROP TABLE IF EXISTS medicine");
        db.execSQL("DROP TABLE IF EXISTS history");
        onCreate(db);
    }

    public int addMedicine(String name, String dosage, int hour, int minute) {
        ContentValues v = new ContentValues();
        v.put("name", name); v.put("dosage", dosage);
        v.put("hour", hour); v.put("minute", minute);
        return (int) getWritableDatabase().insert("medicine", null, v);
    }

    public List<Medicine> getMedicines() {
        List<Medicine> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id,name,dosage,hour,minute FROM medicine ORDER BY hour, minute", null);
        while (c.moveToNext())
            list.add(new Medicine(c.getInt(0), c.getString(1), c.getString(2), c.getInt(3), c.getInt(4)));
        c.close();
        return list;
    }

    public void deleteMedicine(int id) {
        getWritableDatabase().delete("medicine", "id=?", new String[]{String.valueOf(id)});
    }

    public void addHistory(int medId, String name) {
        String now = new SimpleDateFormat("yyyy-MM-dd  HH:mm", Locale.getDefault()).format(new Date());
        ContentValues v = new ContentValues();
        v.put("med_id", medId); v.put("name", name); v.put("taken_at", now);
        getWritableDatabase().insert("history", null, v);
    }

    // Ada dawase me medicine eka "Taken" kala da?
    public boolean isTakenToday(int medId) {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM history WHERE med_id=? AND taken_at LIKE ?",
                new String[]{String.valueOf(medId), today + "%"});
        c.moveToFirst();
        boolean taken = c.getInt(0) > 0;
        c.close();
        return taken;
    }

    public List<String> getHistory() {
        List<String> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT name, taken_at FROM history ORDER BY id DESC", null);
        while (c.moveToNext())
            list.add(c.getString(0) + "\n" + c.getString(1));
        c.close();
        return list;
    }
}