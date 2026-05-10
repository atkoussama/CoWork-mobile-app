package com.example.myapplication.utils;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.example.myapplication.R;

public class NotificationHelper {

    private static final String CHANNEL_ID_BOOKING = "booking_notifications";
    private static final String CHANNEL_ID_MESSAGE = "message_notifications";
    private static final int BOOKING_REQUEST_NOTIFICATION_ID = 1001;
    private static final int BOOKING_CONFIRMED_NOTIFICATION_ID = 1002;
    private static final int NEW_MESSAGE_NOTIFICATION_ID = 2001;

    private Context context;
    private NotificationManager notificationManager;

    public NotificationHelper(Context context) {
        this.context = context;
        this.notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        createNotificationChannels();
    }

    /**
     * Create notification channels for different types of notifications
     * Required for Android 8.0+ (API level 26+)
     */
    private void createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Booking notifications channel
            NotificationChannel bookingChannel = new NotificationChannel(
                    CHANNEL_ID_BOOKING,
                    "Réservations",
                    NotificationManager.IMPORTANCE_HIGH
            );
            bookingChannel.setDescription("Notifications pour les demandes et confirmations de réservation");
            bookingChannel.enableLights(true);
            bookingChannel.enableVibration(true);
            notificationManager.createNotificationChannel(bookingChannel);

            // Message notifications channel
            NotificationChannel messageChannel = new NotificationChannel(
                    CHANNEL_ID_MESSAGE,
                    "Messages",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            messageChannel.setDescription("Notifications pour les nouveaux messages");
            messageChannel.enableVibration(true);
            notificationManager.createNotificationChannel(messageChannel);
        }
    }

    /**
     * Send notification when a booking request is received
     */
    public void notifyBookingRequest(String spaceName, String clientName, String date, String time) {
        String title = "Nouvelle demande de réservation";
        String message = clientName + " demande à réserver " + spaceName + " le " + date + " à " + time;

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID_BOOKING)
                .setSmallIcon(R.drawable.ic_home)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setVibrate(new long[]{0, 500, 250, 500});

        notificationManager.notify(BOOKING_REQUEST_NOTIFICATION_ID, builder.build());
    }

    /**
     * Send notification when a booking is confirmed
     */
    public void notifyBookingConfirmed(String spaceName, String date, String time) {
        String title = "Réservation confirmée";
        String message = "Votre réservation pour " + spaceName + " le " + date + " à " + time + " est confirmée!";

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID_BOOKING)
                .setSmallIcon(R.drawable.ic_home)
                .setContentTitle(title)
                .setContentText(message)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setVibrate(new long[]{0, 250, 250, 250});

        notificationManager.notify(BOOKING_CONFIRMED_NOTIFICATION_ID, builder.build());
    }

    /**
     * Send notification when a booking is rejected
     */
    public void notifyBookingRejected(String spaceName, String date) {
        String title = "Réservation rejetée";
        String message = "Votre demande de réservation pour " + spaceName + " le " + date + " a été rejetée";

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID_BOOKING)
                .setSmallIcon(R.drawable.ic_home)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);

        notificationManager.notify(BOOKING_CONFIRMED_NOTIFICATION_ID + 1, builder.build());
    }

    /**
     * Send notification for new message
     */
    public void notifyNewMessage(String senderName, String messagePreview) {
        String title = "Nouveau message de " + senderName;
        String message = messagePreview.length() > 50 ? messagePreview.substring(0, 50) + "..." : messagePreview;

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID_MESSAGE)
                .setSmallIcon(R.drawable.ic_messages)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setVibrate(new long[]{0, 250});

        notificationManager.notify(NEW_MESSAGE_NOTIFICATION_ID, builder.build());
    }

    /**
     * Cancel a notification
     */
    public void cancelNotification(int notificationId) {
        notificationManager.cancel(notificationId);
    }

    /**
     * Cancel all notifications
     */
    public void cancelAllNotifications() {
        notificationManager.cancelAll();
    }
}
