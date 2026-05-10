package com.example.myapplication.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.example.myapplication.ChatActivity;
import com.example.myapplication.R;
import com.example.myapplication.database.DBHelper;
import com.example.myapplication.model.Booking;

import java.util.List;

public class BookingAdapter extends ArrayAdapter<Booking> {

    private Context context;
    private List<Booking> bookings;
    private DBHelper dbHelper;
    private int currentUserId;

    public BookingAdapter(Context context, List<Booking> bookings, int currentUserId) {
        super(context, 0, bookings);
        this.context = context;
        this.bookings = bookings;
        this.currentUserId = currentUserId;
        this.dbHelper = new DBHelper(context);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_booking, parent, false);
        }

        Booking booking = bookings.get(position);

        TextView tvSpaceName = convertView.findViewById(R.id.tv_booking_space_name);
        TextView tvDate = convertView.findViewById(R.id.tv_booking_date);
        TextView tvTime = convertView.findViewById(R.id.tv_booking_time);
        TextView tvStatus = convertView.findViewById(R.id.tv_booking_status);
        Button btnMessage = convertView.findViewById(R.id.btn_message_client);
        Button btnCancel = convertView.findViewById(R.id.btn_cancel_booking);

        if (tvSpaceName != null) tvSpaceName.setText(booking.getSpaceName());
        if (tvDate != null) tvDate.setText("Date: " + booking.getDate());
        if (tvTime != null) tvTime.setText("Horaire: " + booking.getStartTime() + " → " + booking.getEndTime());
        
        if (tvStatus != null) {
            String status = booking.getStatus();
            if ("pending".equalsIgnoreCase(status) || "en_attente".equalsIgnoreCase(status)) {
                tvStatus.setText("⏳ En attente");
                tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_orange_dark));
            } else if ("confirmed".equalsIgnoreCase(status) || "acceptee".equalsIgnoreCase(status)) {
                tvStatus.setText("✓ Confirmée");
                tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
            } else if ("completed".equalsIgnoreCase(status)) {
                tvStatus.setText("✓ Complétée");
                tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
            } else if ("cancelled".equalsIgnoreCase(status) || "refusee".equalsIgnoreCase(status)) {
                tvStatus.setText("✗ Annulée");
                tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_red_dark));
            } else {
                tvStatus.setText(status);
            }
        }

        // Cancel button - deletes the booking
        if (btnCancel != null) {
            btnCancel.setOnClickListener(v -> {
                if (dbHelper.deleteBooking(booking.getId())) {
                    bookings.remove(position);
                    notifyDataSetChanged();
                    Toast.makeText(context, "Réservation annulée", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(context, "Erreur lors de l'annulation", Toast.LENGTH_SHORT).show();
                }
            });
        }

        // Message button - only available if booking is confirmed
        if (btnMessage != null) {
            String status = booking.getStatus();
            // Afficher le bouton si le statut est "confirmed", "acceptee", ou "completed"
            if ("confirmed".equalsIgnoreCase(status) || "acceptee".equalsIgnoreCase(status) || "completed".equalsIgnoreCase(status)) {
                btnMessage.setVisibility(View.VISIBLE);
                btnMessage.setText("Discuter");
                btnMessage.setOnClickListener(v -> {
                    // Get the provider's real name from database
                    String providerName = dbHelper.getUserNameById(booking.getProviderId());
                    
                    Intent chatIntent = new Intent(context, ChatActivity.class);
                    chatIntent.putExtra("otherUserId", booking.getProviderId());
                    chatIntent.putExtra("otherUserName", providerName); // Use real name instead of "Prestataire"
                    context.startActivity(chatIntent);
                });
            } else {
                btnMessage.setVisibility(View.GONE);
            }
        }

        return convertView;
    }
}
