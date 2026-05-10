package com.example.myapplication.adapter;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.example.myapplication.R;
import com.example.myapplication.ChatActivity;
import com.example.myapplication.database.DBHelper;
import com.example.myapplication.model.Booking;

import java.util.List;

public class BookingRequestAdapter extends BaseAdapter {

    private Context context;
    private List<Booking> bookingRequests;
    private DBHelper dbHelper;
    private LayoutInflater inflater;

    public BookingRequestAdapter(Context context, List<Booking> bookingRequests, DBHelper dbHelper) {
        this.context = context;
        this.bookingRequests = bookingRequests;
        this.dbHelper = dbHelper;
        this.inflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
        return bookingRequests != null ? bookingRequests.size() : 0;
    }

    @Override
    public Object getItem(int position) {
        return bookingRequests.get(position);
    }

    @Override
    public long getItemId(int position) {
        return bookingRequests.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_booking_request, parent, false);
            holder = new ViewHolder();
            holder.tvClientName = convertView.findViewById(R.id.tv_client_name);
            holder.tvSpaceName = convertView.findViewById(R.id.tv_space_name);
            holder.tvStatus = convertView.findViewById(R.id.tv_booking_status);
            holder.btnAccept = convertView.findViewById(R.id.btn_accept_booking);
            holder.btnRefuse = convertView.findViewById(R.id.btn_refuse_booking);
            holder.btnMessage = convertView.findViewById(R.id.btn_message_client);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Booking booking = bookingRequests.get(position);

        holder.tvClientName.setText("Client: " + booking.getClientName());
        holder.tvSpaceName.setText("Espace: " + booking.getSpaceName());
        
        // Display date and time
        // endTime contains "YYYY-MM-DD HH:MM" (end date and time combined)
        String endDateTime = booking.getEndTime(); // This now contains the full end date and time
        String dateTimeInfo = booking.getDate() + " " + booking.getStartTime() + " → " + endDateTime;
        TextView tvDateTime = convertView.findViewById(R.id.tv_booking_datetime);
        if (tvDateTime != null) {
            tvDateTime.setText("📅 " + dateTimeInfo);
        }
        
        // Set status color
        String status = booking.getStatus();
        switch (status) {
            case "en_attente":
                holder.tvStatus.setText("⏳ En attente");
                holder.tvStatus.setTextColor(Color.parseColor("#FF9800"));
                holder.btnAccept.setEnabled(true);
                holder.btnRefuse.setEnabled(true);
                break;
            case "acceptee":
                holder.tvStatus.setText("✓ Acceptée");
                holder.tvStatus.setTextColor(Color.parseColor("#4CAF50"));
                holder.btnAccept.setEnabled(false);
                holder.btnRefuse.setEnabled(false);
                break;
            case "refusee":
                holder.tvStatus.setText("✗ Refusée");
                holder.tvStatus.setTextColor(Color.parseColor("#F44336"));
                holder.btnAccept.setEnabled(false);
                holder.btnRefuse.setEnabled(false);
                break;
        }

        // Accept button
        holder.btnAccept.setOnClickListener(v -> {
            if (dbHelper.updateBookingStatus(booking.getId(), "acceptee")) {
                Toast.makeText(context, "Réservation acceptée", Toast.LENGTH_SHORT).show();
                // Update UI - remove from list
                bookingRequests.remove(position);
                notifyDataSetChanged();
            } else {
                Toast.makeText(context, "Erreur lors de l'acceptation", Toast.LENGTH_SHORT).show();
            }
        });

        // Refuse button
        holder.btnRefuse.setOnClickListener(v -> {
            if (dbHelper.updateBookingStatus(booking.getId(), "refusee")) {
                Toast.makeText(context, "Réservation refusée", Toast.LENGTH_SHORT).show();
                // Update UI - remove from list
                bookingRequests.remove(position);
                notifyDataSetChanged();
            } else {
                Toast.makeText(context, "Erreur lors du refus", Toast.LENGTH_SHORT).show();
            }
        });

        // Message button
        holder.btnMessage.setOnClickListener(v -> {
            Intent intent = new Intent(context, ChatActivity.class);
            intent.putExtra("otherUserId", booking.getClientId());
            intent.putExtra("otherUserName", booking.getClientName());
            context.startActivity(intent);
        });

        return convertView;
    }

    public void updateBookings(List<Booking> newBookings) {
        this.bookingRequests = newBookings;
        notifyDataSetChanged();
    }

    static class ViewHolder {
        TextView tvClientName;
        TextView tvSpaceName;
        TextView tvStatus;
        Button btnAccept;
        Button btnRefuse;
        Button btnMessage;
    }
}
