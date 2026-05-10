package com.example.myapplication.utils;

import android.content.ContentValues;
import android.content.Context;
import android.provider.CalendarContract;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class CalendarManager {

    private Context context;
    private SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE);

    public CalendarManager(Context context) {
        this.context = context;
    }

    /**
     * Add a booking event to the device calendar
     * @param spaceName Name of the space being booked
     * @param clientName Name of the client making the booking
     * @param date Booking date (format: dd/MM/yyyy)
     * @param startTime Start time (format: HH:mm)
     * @param endTime End time (format: HH:mm)
     * @param location Location of the space
     */
    public void addBookingToCalendar(String spaceName, String clientName, String date, 
                                     String startTime, String endTime, String location) {
        try {
            // Parse date and time
            String dateTimeStr = date + " " + startTime;
            long startMillis = sdf.parse(dateTimeStr).getTime();
            
            String endDateTimeStr = date + " " + endTime;
            long endMillis = sdf.parse(endDateTimeStr).getTime();

            // Create event details
            ContentValues event = new ContentValues();
            event.put(CalendarContract.Events.TITLE, "Réservation: " + spaceName);
            event.put(CalendarContract.Events.DESCRIPTION, 
                    "Client: " + clientName + "\nEspace: " + spaceName);
            event.put(CalendarContract.Events.DTSTART, startMillis);
            event.put(CalendarContract.Events.DTEND, endMillis);
            event.put(CalendarContract.Events.EVENT_LOCATION, location);
            event.put(CalendarContract.Events.CALENDAR_ID, 1); // Default calendar
            event.put(CalendarContract.Events.EVENT_TIMEZONE, "Africa/Casablanca");

            // Insert event
            context.getContentResolver().insert(CalendarContract.Events.CONTENT_URI, event);
            Toast.makeText(context, "Événement ajouté au calendrier", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(context, "Erreur lors de l'ajout au calendrier", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Check availability for a specific date/time
     * @param date Date in format dd/MM/yyyy
     * @param startTime Start time in format HH:mm
     * @param endTime End time in format HH:mm
     * @return true if available, false if there's a conflict
     */
    public boolean isTimeSlotAvailable(String date, String startTime, String endTime) {
        try {
            String dateTimeStr = date + " " + startTime;
            long startMillis = sdf.parse(dateTimeStr).getTime();
            
            String endDateTimeStr = date + " " + endTime;
            long endMillis = sdf.parse(endDateTimeStr).getTime();

            // Query calendar for conflicting events
            String[] projection = {CalendarContract.Events._ID};
            String selection = CalendarContract.Events.DTSTART + " < ? AND " +
                              CalendarContract.Events.DTEND + " > ?";
            String[] selectionArgs = {String.valueOf(endMillis), String.valueOf(startMillis)};

            var cursor = context.getContentResolver().query(
                    CalendarContract.Events.CONTENT_URI,
                    projection,
                    selection,
                    selectionArgs,
                    null
            );

            boolean isAvailable = cursor != null && cursor.getCount() == 0;
            if (cursor != null) {
                cursor.close();
            }
            return isAvailable;
        } catch (Exception e) {
            e.printStackTrace();
            return true; // Assume available if error occurs
        }
    }

    /**
     * Get available time slots for a specific date
     * @param date Date to check (format: dd/MM/yyyy)
     * @return Array of available time slots
     */
    public String[] getAvailableSlots(String date) {
        // This is a simplified version - in production, you'd query the calendar
        // and booking database to determine actual available slots
        return new String[]{
            "09:00 - 10:00",
            "10:00 - 11:00",
            "11:00 - 12:00",
            "14:00 - 15:00",
            "15:00 - 16:00",
            "16:00 - 17:00"
        };
    }

    /**
     * Format date and time for display
     * @param date Date in format dd/MM/yyyy
     * @param time Time in format HH:mm
     * @return Formatted string
     */
    public String formatDateTime(String date, String time) {
        return date + " à " + time;
    }

    /**
     * Get calendar event count for a specific date
     * @param date Date to check (format: dd/MM/yyyy)
     * @return Number of events on that date
     */
    public int getEventCountForDate(String date) {
        try {
            String[] parts = date.split("/");
            Calendar calendar = Calendar.getInstance();
            calendar.set(Integer.parseInt(parts[2]), 
                        Integer.parseInt(parts[1]) - 1, 
                        Integer.parseInt(parts[0]), 0, 0, 0);
            
            long startMillis = calendar.getTimeInMillis();
            calendar.add(Calendar.DAY_OF_MONTH, 1);
            long endMillis = calendar.getTimeInMillis();

            String[] projection = {CalendarContract.Events._ID};
            String selection = CalendarContract.Events.DTSTART + " >= ? AND " +
                              CalendarContract.Events.DTSTART + " < ?";
            String[] selectionArgs = {String.valueOf(startMillis), String.valueOf(endMillis)};

            var cursor = context.getContentResolver().query(
                    CalendarContract.Events.CONTENT_URI,
                    projection,
                    selection,
                    selectionArgs,
                    null
            );

            int count = cursor != null ? cursor.getCount() : 0;
            if (cursor != null) {
                cursor.close();
            }
            return count;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }
}
