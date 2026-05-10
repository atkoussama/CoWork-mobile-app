package com.example.myapplication.utils;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.provider.CalendarContract;
import android.widget.Toast;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Helper class to manage calendar integration
 * Adds booking events to the user's device calendar
 */
public class CalendarIntegrationHelper {

    private Context context;
    private ContentResolver contentResolver;
    private static final String CALENDAR_NAME = "Coworking Bookings";
    private static final String CALENDAR_ACCOUNT = "coworking@local.app";

    public CalendarIntegrationHelper(Context context) {
        this.context = context;
        this.contentResolver = context.getContentResolver();
    }

    /**
     * Add a booking event to the device calendar
     *
     * @param spaceName Name of the space
     * @param date Date in format "dd/MM/yyyy"
     * @param startTime Start time in format "HH:mm"
     * @param endTime End time in format "HH:mm"
     * @param location Space location
     * @param description Booking details
     */
    public void addBookingToCalendar(String spaceName, String date, String startTime, String endTime, String location, String description) {
        try {
            // Parse date and time
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

            Date parsedDate = dateFormat.parse(date);
            Date parsedStartTime = timeFormat.parse(startTime);
            Date parsedEndTime = timeFormat.parse(endTime);

            // Create calendar instances
            Calendar calendarStart = Calendar.getInstance();
            calendarStart.setTime(parsedDate);
            calendarStart.set(Calendar.HOUR_OF_DAY, parsedStartTime.getHours());
            calendarStart.set(Calendar.MINUTE, parsedStartTime.getMinutes());

            Calendar calendarEnd = Calendar.getInstance();
            calendarEnd.setTime(parsedDate);
            calendarEnd.set(Calendar.HOUR_OF_DAY, parsedEndTime.getHours());
            calendarEnd.set(Calendar.MINUTE, parsedEndTime.getMinutes());

            // Create event
            ContentValues event = new ContentValues();
            event.put(CalendarContract.Events.CALENDAR_ID, 1); // Primary calendar
            event.put(CalendarContract.Events.TITLE, "Réservation: " + spaceName);
            event.put(CalendarContract.Events.DESCRIPTION, description != null ? description : "Réservation d'espace coworking");
            event.put(CalendarContract.Events.EVENT_LOCATION, location);
            event.put(CalendarContract.Events.DTSTART, calendarStart.getTimeInMillis());
            event.put(CalendarContract.Events.DTEND, calendarEnd.getTimeInMillis());
            event.put(CalendarContract.Events.EVENT_TIMEZONE, TimeZone.getDefault().getID());
            event.put(CalendarContract.Events.HAS_ALARM, 1); // Add reminder

            // Insert event to calendar
            Uri uri = contentResolver.insert(CalendarContract.Events.CONTENT_URI, event);

            if (uri != null) {
                // Add notification/alarm 30 minutes before
                addCalendarReminder(Long.parseLong(uri.getLastPathSegment()));
                Toast.makeText(context, "Événement ajouté au calendrier", Toast.LENGTH_SHORT).show();
            }

        } catch (ParseException e) {
            e.printStackTrace();
            Toast.makeText(context, "Erreur lors de l'ajout au calendrier", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Add a reminder/alarm to a calendar event
     *
     * @param eventId The ID of the event
     */
    private void addCalendarReminder(long eventId) {
        try {
            ContentValues reminder = new ContentValues();
            reminder.put(CalendarContract.Reminders.EVENT_ID, eventId);
            reminder.put(CalendarContract.Reminders.MINUTES, 30); // Remind 30 minutes before
            reminder.put(CalendarContract.Reminders.METHOD, CalendarContract.Reminders.METHOD_ALERT);

            contentResolver.insert(CalendarContract.Reminders.CONTENT_URI, reminder);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Check if a time slot is available (no conflicts with other bookings)
     *
     * @param date Date to check
     * @param startTime Start time
     * @param endTime End time
     * @return true if time slot is available, false otherwise
     */
    public boolean isTimeSlotAvailable(String date, String startTime, String endTime) {
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

            Date parsedDate = dateFormat.parse(date);
            Date parsedStartTime = timeFormat.parse(startTime);
            Date parsedEndTime = timeFormat.parse(endTime);

            Calendar calendarStart = Calendar.getInstance();
            calendarStart.setTime(parsedDate);
            calendarStart.set(Calendar.HOUR_OF_DAY, parsedStartTime.getHours());
            calendarStart.set(Calendar.MINUTE, parsedStartTime.getMinutes());

            Calendar calendarEnd = Calendar.getInstance();
            calendarEnd.setTime(parsedDate);
            calendarEnd.set(Calendar.HOUR_OF_DAY, parsedEndTime.getHours());
            calendarEnd.set(Calendar.MINUTE, parsedEndTime.getMinutes());

            // Check for conflicts
            String[] projection = new String[]{CalendarContract.Events._ID};
            String selection = CalendarContract.Events.DTSTART + " < ? AND " +
                    CalendarContract.Events.DTEND + " > ?";
            String[] selectionArgs = new String[]{
                    String.valueOf(calendarEnd.getTimeInMillis()),
                    String.valueOf(calendarStart.getTimeInMillis())
            };

            int count = contentResolver.query(
                    CalendarContract.Events.CONTENT_URI,
                    projection,
                    selection,
                    selectionArgs,
                    null
            ).getCount();

            return count == 0;

        } catch (ParseException e) {
            e.printStackTrace();
            return true; // Assume available if error
        }
    }
}
