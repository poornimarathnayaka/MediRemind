package com.example.mediremind;

public class Medicine {
    public int id;
    public String name, dosage;
    public int hour, minute;

    public Medicine(int id, String name, String dosage, int hour, int minute) {
        this.id = id; this.name = name; this.dosage = dosage;
        this.hour = hour; this.minute = minute;
    }

    @Override
    public String toString() {
        return String.format("%02d:%02d   %s  (%s)", hour, minute, name, dosage);
    }
}