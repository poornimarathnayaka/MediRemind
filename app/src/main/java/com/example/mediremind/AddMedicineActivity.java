package com.example.mediremind;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TimePicker;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;

public class AddMedicineActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add);
        getWindow().setStatusBarColor(android.graphics.Color.parseColor("#00796B"));

        EditText etName = findViewById(R.id.etName);
        EditText etDosage = findViewById(R.id.etDosage);
        TimePicker tp = findViewById(R.id.timePicker);
        tp.setIs24HourView(true);
        Button btnSave = findViewById(R.id.btnSave);

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String dosage = etDosage.getText().toString().trim();
            if (name.isEmpty()) { etName.setError("Enter medicine name"); return; }

            int hour = tp.getHour(), minute = tp.getMinute();
            int id = new DBHelper(this).addMedicine(name, dosage, hour, minute);
            setAlarm(this, id, name, hour, minute);
            Toast.makeText(this, "Medicine saved & reminder set", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    public static void setAlarm(Context ctx, int id, String name, int hour, int minute) {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, hour);
        cal.set(Calendar.MINUTE, minute);
        cal.set(Calendar.SECOND, 0);
        if (cal.before(Calendar.getInstance())) cal.add(Calendar.DAY_OF_YEAR, 1);

        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        am.setRepeating(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(),
                AlarmManager.INTERVAL_DAY, buildPending(ctx, id, name));
    }

    public static void cancelAlarm(Context ctx, int id) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        am.cancel(buildPending(ctx, id, ""));
    }

    private static PendingIntent buildPending(Context ctx, int id, String name) {
        Intent i = new Intent(ctx, ReminderReceiver.class);
        i.putExtra("name", name);
        i.putExtra("id", id);
        return PendingIntent.getBroadcast(ctx, id, i,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }
}