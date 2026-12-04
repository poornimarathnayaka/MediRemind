package com.example.mediremind;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    DBHelper db;
    ListView listView;
    TextView tvGreeting, tvDate, tvSummary;
    ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        getWindow().setStatusBarColor(Color.parseColor("#00796B"));

        db = new DBHelper(this);
        listView = findViewById(R.id.listSchedule);
        tvGreeting = findViewById(R.id.tvGreeting);
        tvDate = findViewById(R.id.tvDate);
        tvSummary = findViewById(R.id.tvSummary);
        progress = findViewById(R.id.progress);
        listView.setEmptyView(findViewById(R.id.tvEmpty));

        // Android 13+ notification permission
        if (Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }

        findViewById(R.id.btnAdd).setOnClickListener(v ->
                startActivity(new Intent(this, AddMedicineActivity.class)));
        findViewById(R.id.btnHistory).setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));

        int h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        tvGreeting.setText(h < 12 ? "Good morning" : h < 17 ? "Good afternoon" : "Good evening");
        tvDate.setText(new SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(new Date()));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSchedule();
    }

    private void loadSchedule() {
        List<Medicine> meds = db.getMedicines();
        listView.setAdapter(new MedicineAdapter(this, meds, db, this::loadSchedule));

        int taken = 0;
        for (Medicine m : meds) if (db.isTakenToday(m.id)) taken++;
        tvSummary.setText(taken + " of " + meds.size() + " taken today");
        progress.setMax(Math.max(meds.size(), 1));
        progress.setProgress(taken);
    }
}