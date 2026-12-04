package com.example.mediremind;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;

public class HistoryActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        getWindow().setStatusBarColor(Color.parseColor("#00796B"));

        ListView lv = findViewById(R.id.listHistory);
        lv.setEmptyView(findViewById(R.id.tvEmptyHistory));
        lv.setAdapter(new ArrayAdapter<>(this, R.layout.item_history, R.id.tvHistory,
                new DBHelper(this).getHistory()));
    }
}