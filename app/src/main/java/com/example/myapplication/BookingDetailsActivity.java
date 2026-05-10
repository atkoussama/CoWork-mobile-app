package com.example.myapplication;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.database.DBHelper;

import java.util.Calendar;

public class BookingDetailsActivity extends AppCompatActivity {

    private int spaceId;
    private int spaceSellerId;
    private String spaceName;
    private DBHelper dbHelper;
    
    private TextView tvStartDate;
    private TextView tvStartTime;
    private TextView tvEndDate;
    private TextView tvEndTime;
    private Button btnConfirmBooking;
    
    private Calendar startCalendar;
    private Calendar endCalendar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_details);

        // Get data from intent
        Intent intent = getIntent();
        spaceId = intent.getIntExtra("space_id", -1);
        spaceSellerId = intent.getIntExtra("space_seller_id", -1);
        spaceName = intent.getStringExtra("space_name");

        dbHelper = new DBHelper(this);

        // Initialize UI elements
        tvStartDate = findViewById(R.id.tv_start_date);
        tvStartTime = findViewById(R.id.tv_start_time);
        tvEndDate = findViewById(R.id.tv_end_date);
        tvEndTime = findViewById(R.id.tv_end_time);
        btnConfirmBooking = findViewById(R.id.btn_confirm_booking);

        // Initialize calendars
        startCalendar = Calendar.getInstance();
        endCalendar = Calendar.getInstance();
        endCalendar.add(Calendar.DAY_OF_MONTH, 1);

        // Set click listeners for date/time pickers
        tvStartDate.setOnClickListener(v -> showStartDatePicker());
        tvStartTime.setOnClickListener(v -> showStartTimePicker());
        tvEndDate.setOnClickListener(v -> showEndDatePicker());
        tvEndTime.setOnClickListener(v -> showEndTimePicker());

        // Confirm booking button
        btnConfirmBooking.setOnClickListener(v -> confirmBooking());

        // Cancel button
        Button btnCancel = findViewById(R.id.btn_cancel_booking);
        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> finish());
        }

        // Update display
        updateStartDateDisplay();
        updateStartTimeDisplay();
        updateEndDateDisplay();
        updateEndTimeDisplay();
    }

    private void showStartDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    startCalendar.set(Calendar.YEAR, year);
                    startCalendar.set(Calendar.MONTH, month);
                    startCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    updateStartDateDisplay();
                },
                startCalendar.get(Calendar.YEAR),
                startCalendar.get(Calendar.MONTH),
                startCalendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void showStartTimePicker() {
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    startCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    startCalendar.set(Calendar.MINUTE, minute);
                    updateStartTimeDisplay();
                },
                startCalendar.get(Calendar.HOUR_OF_DAY),
                startCalendar.get(Calendar.MINUTE),
                true
        );
        timePickerDialog.show();
    }

    private void showEndDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    endCalendar.set(Calendar.YEAR, year);
                    endCalendar.set(Calendar.MONTH, month);
                    endCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    updateEndDateDisplay();
                },
                endCalendar.get(Calendar.YEAR),
                endCalendar.get(Calendar.MONTH),
                endCalendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void showEndTimePicker() {
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    endCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    endCalendar.set(Calendar.MINUTE, minute);
                    updateEndTimeDisplay();
                },
                endCalendar.get(Calendar.HOUR_OF_DAY),
                endCalendar.get(Calendar.MINUTE),
                true
        );
        timePickerDialog.show();
    }

    private void updateStartDateDisplay() {
        String dateStr = formatDate(startCalendar);
        tvStartDate.setText("Du: " + dateStr);
    }

    private void updateStartTimeDisplay() {
        String timeStr = formatTime(startCalendar);
        tvStartTime.setText("À: " + timeStr);
    }

    private void updateEndDateDisplay() {
        String dateStr = formatDate(endCalendar);
        tvEndDate.setText("Au: " + dateStr);
    }

    private void updateEndTimeDisplay() {
        String timeStr = formatTime(endCalendar);
        tvEndTime.setText("À: " + timeStr);
    }

    private String formatDate(Calendar calendar) {
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        int month = calendar.get(Calendar.MONTH) + 1;
        int year = calendar.get(Calendar.YEAR);
        return String.format("%02d/%02d/%04d", day, month, year);
    }

    private String formatTime(Calendar calendar) {
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);
        return String.format("%02d:%02d", hour, minute);
    }

    private void confirmBooking() {
        // Validate dates
        if (endCalendar.before(startCalendar)) {
            Toast.makeText(this, "La date de fin doit être après la date de début", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get current user ID
        SharedPreferences prefs = getSharedPreferences("CoworkingApp", 0);
        int currentUserId = prefs.getInt("userId", -1);

        if (currentUserId == -1) {
            Toast.makeText(this, "Erreur: Utilisateur non trouvé", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check if current user is the space owner
        if (currentUserId == spaceSellerId) {
            Toast.makeText(this, "Vous ne pouvez pas réserver votre propre espace", Toast.LENGTH_SHORT).show();
            return;
        }

        String startDate = formatDate(startCalendar);
        String startTime = formatTime(startCalendar);
        String endDate = formatDate(endCalendar);
        String endTime = formatTime(endCalendar);

        // Create booking with date/time details
        // We'll store end_date and end_time combined as "YYYY-MM-DD HH:MM" in the endTime parameter
        String endDateTimeString = endDate + " " + endTime;
        long bookingId = dbHelper.addBooking(spaceId, currentUserId, spaceSellerId, startDate, startTime, endDateTimeString, "");

        if (bookingId != -1) {
            Toast.makeText(this, "Demande de réservation envoyée !", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Erreur lors de la demande de réservation", Toast.LENGTH_SHORT).show();
        }
    }
}
