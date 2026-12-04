package com.example.mediremind;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import com.google.android.material.button.MaterialButton;
import java.util.List;
import java.util.Locale;

public class MedicineAdapter extends ArrayAdapter<Medicine> {

    private final DBHelper db;
    private final Runnable onChange;

    public MedicineAdapter(Context ctx, List<Medicine> list, DBHelper db, Runnable onChange) {
        super(ctx, 0, list);
        this.db = db;
        this.onChange = onChange;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_medicine, parent, false);
        }
        Medicine m = getItem(position);

        TextView tvTime = convertView.findViewById(R.id.tvTime);
        TextView tvName = convertView.findViewById(R.id.tvName);
        TextView tvDosage = convertView.findViewById(R.id.tvDosage);
        MaterialButton btnTaken = convertView.findViewById(R.id.btnTaken);
        ImageButton btnDelete = convertView.findViewById(R.id.btnDelete);

        tvTime.setText(String.format(Locale.getDefault(), "%02d:%02d", m.hour, m.minute));
        tvName.setText(m.name);
        tvDosage.setText(TextUtils.isEmpty(m.dosage) ? "No dosage added" : m.dosage);

        btnTaken.setTextColor(Color.WHITE);
        if (db.isTakenToday(m.id)) {
            btnTaken.setText("✔ Done");
            btnTaken.setEnabled(false);
            btnTaken.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#43A047")));
        } else {
            btnTaken.setText("Taken");
            btnTaken.setEnabled(true);
            btnTaken.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#00796B")));
            btnTaken.setOnClickListener(v -> {
                db.addHistory(m.id, m.name);
                Toast.makeText(getContext(), m.name + " marked as taken", Toast.LENGTH_SHORT).show();
                onChange.run();
            });
        }

        btnDelete.setOnClickListener(v ->
                new AlertDialog.Builder(getContext())
                        .setTitle("Delete " + m.name + "?")
                        .setMessage("The reminder will also be removed.")
                        .setPositiveButton("Delete", (d, w) -> {
                            AddMedicineActivity.cancelAlarm(getContext(), m.id);
                            db.deleteMedicine(m.id);
                            onChange.run();
                        })
                        .setNegativeButton("Cancel", null)
                        .show());

        return convertView;
    }
}