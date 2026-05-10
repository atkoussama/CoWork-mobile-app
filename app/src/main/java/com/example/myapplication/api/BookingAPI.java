package com.example.myapplication.api;

import android.content.Context;

import com.example.myapplication.database.DBHelper;
import com.example.myapplication.model.Booking;
import com.example.myapplication.utils.NotificationHelper;
import com.example.myapplication.utils.CalendarManager;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Booking API - Local implementation for managing reservations
 * Handles all booking-related operations with notifications and calendar integration
 */
public class BookingAPI {

    private DBHelper dbHelper;
    private NotificationHelper notificationHelper;
    private CalendarManager calendarManager;
    private Context context;

    public BookingAPI(Context context, DBHelper dbHelper) {
        this.context = context;
        this.dbHelper = dbHelper;
        this.notificationHelper = new NotificationHelper(context);
        this.calendarManager = new CalendarManager(context);
    }

    /**
     * Create a new booking request
     *
     * @param spaceId Space to book
     * @param clientId Client requesting booking
     * @param providerId Provider of the space
     * @param date Booking date (dd/MM/yyyy)
     * @param startTime Start time (HH:mm)
     * @param endTime End time (HH:mm)
     * @param description Additional description
     * @return true if booking created successfully
     */
    public boolean createBooking(int spaceId, int clientId, int providerId, String date, String startTime, String endTime, String description) {
        try {
            // Validate date and time
            if (!isValidDateTime(date, startTime, endTime)) {
                return false;
            }

            // Check for time conflicts
            if (!isTimeSlotAvailable(spaceId, date, startTime, endTime)) {
                return false;
            }

            // Create booking
            long bookingId = dbHelper.addBooking(spaceId, clientId, providerId, date, startTime, endTime, description);

            if (bookingId != -1) {
                // Get space name for notification
                String spaceName = dbHelper.getSpaceNameById(spaceId);

                // Send notification to provider
                notificationHelper.notifyBookingRequest(spaceName, dbHelper.getUserNameById(clientId), date, startTime);

                return true;
            }

            return false;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Confirm a booking request
     *
     * @param bookingId ID of the booking to confirm
     * @return true if confirmed successfully
     */
    public boolean confirmBooking(int bookingId) {
        try {
            Booking booking = dbHelper.getBookingById(bookingId);
            if (booking == null) {
                return false;
            }

            // Update status
            if (dbHelper.updateBookingStatus(bookingId, "confirmed")) {
                // Add to device calendar
                calendarManager.addBookingToCalendar(
                        booking.getSpaceName(),
                        booking.getClientName(),
                        booking.getDate(),
                        booking.getStartTime(),
                        booking.getEndTime(),
                        "Coworking Space"
                );

                // Send confirmation notification
                notificationHelper.notifyBookingConfirmed(
                        booking.getSpaceName(),
                        booking.getDate(),
                        booking.getStartTime()
                );

                return true;
            }

            return false;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Reject a booking request
     *
     * @param bookingId ID of the booking to reject
     * @return true if rejected successfully
     */
    public boolean rejectBooking(int bookingId) {
        try {
            Booking booking = dbHelper.getBookingById(bookingId);
            if (booking == null) {
                return false;
            }

            // Update status
            if (dbHelper.updateBookingStatus(bookingId, "rejected")) {
                // Send rejection notification
                notificationHelper.notifyBookingRejected(
                        booking.getSpaceName(),
                        booking.getDate()
                );

                return true;
            }

            return false;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Get all bookings for a specific space
     *
     * @param spaceId Space ID
     * @return List of bookings
     */
    public List<Booking> getBookingsForSpace(int spaceId) {
        return dbHelper.getBookingsForSpace(spaceId);
    }

    /**
     * Get all bookings for a client
     *
     * @param clientId Client ID
     * @return List of bookings
     */
    public List<Booking> getClientBookings(int clientId) {
        return dbHelper.getBookingsForClient(clientId);
    }

    /**
     * Check if time slot is available for booking
     *
     * @param spaceId Space ID
     * @param date Date (dd/MM/yyyy)
     * @param startTime Start time (HH:mm)
     * @param endTime End time (HH:mm)
     * @return true if slot is available, false otherwise
     */
    private boolean isTimeSlotAvailable(int spaceId, String date, String startTime, String endTime) {
        try {
            List<Booking> bookings = getBookingsForSpace(spaceId);
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

            Date requestedDate = dateFormat.parse(date);
            Date requestedStart = timeFormat.parse(startTime);
            Date requestedEnd = timeFormat.parse(endTime);

            for (Booking booking : bookings) {
                if ("pending".equals(booking.getStatus()) || "confirmed".equals(booking.getStatus())) {
                    Date bookedDate = dateFormat.parse(booking.getDate());
                    Date bookedStart = timeFormat.parse(booking.getStartTime());
                    Date bookedEnd = timeFormat.parse(booking.getEndTime());

                    // Check if dates match
                    if (requestedDate.equals(bookedDate)) {
                        // Check for time overlap
                        if (!(requestedEnd.before(bookedStart) || requestedStart.after(bookedEnd))) {
                            return false; // Conflict found
                        }
                    }
                }
            }

            return true; // No conflicts

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Validate date and time format
     *
     * @param date Date string (dd/MM/yyyy)
     * @param startTime Start time string (HH:mm)
     * @param endTime End time string (HH:mm)
     * @return true if valid, false otherwise
     */
    private boolean isValidDateTime(String date, String startTime, String endTime) {
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

            dateFormat.setLenient(false);
            timeFormat.setLenient(false);

            Date parsedDate = dateFormat.parse(date);
            Date parsedStart = timeFormat.parse(startTime);
            Date parsedEnd = timeFormat.parse(endTime);

            // Check if end time is after start time
            if (parsedEnd.before(parsedStart) || parsedEnd.equals(parsedStart)) {
                return false;
            }

            // Check if date is in the future
            if (parsedDate.before(new Date())) {
                return false;
            }

            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Get available time slots for a specific space on a given date
     *
     * @param spaceId Space ID
     * @param date Date (dd/MM/yyyy)
     * @return Availability info
     */
    public String getAvailabilityStatus(int spaceId, String date) {
        try {
            List<Booking> bookings = getBookingsForSpace(spaceId);
            int confirmedCount = 0;
            int pendingCount = 0;

            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            Date requestedDate = dateFormat.parse(date);

            for (Booking booking : bookings) {
                Date bookedDate = dateFormat.parse(booking.getDate());
                if (bookedDate.equals(requestedDate)) {
                    if ("confirmed".equals(booking.getStatus())) {
                        confirmedCount++;
                    } else if ("pending".equals(booking.getStatus())) {
                        pendingCount++;
                    }
                }
            }

            if (confirmedCount > 0) {
                return "Partiellement disponible (" + confirmedCount + " réservation(s) confirmée(s))";
            } else if (pendingCount > 0) {
                return "Partiellement disponible (" + pendingCount + " demande(s) en attente)";
            } else {
                return "Entièrement disponible";
            }

        } catch (Exception e) {
            e.printStackTrace();
            return "Statut indisponible";
        }
    }
}
