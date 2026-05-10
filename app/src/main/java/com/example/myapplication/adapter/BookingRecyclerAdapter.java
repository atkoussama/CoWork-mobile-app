package com.example.myapplication.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.database.DBHelper;
import com.example.myapplication.model.Booking;
import com.example.myapplication.utils.NotificationHelper;
import com.example.myapplication.utils.CalendarManager;

import java.util.List;

public class BookingRecyclerAdapter extends RecyclerView.Adapter<BookingRecyclerAdapter.BookingViewHolder> {

    private Context context;
    private List<Booking> bookings;
    private DBHelper dbHelper;
    private NotificationHelper notificationHelper;
    private CalendarManager calendarManager;

    public BookingRecyclerAdapter(Context context, List<Booking> bookings, DBHelper dbHelper) {
        this.context = context;
        this.bookings = bookings;
        this.dbHelper = dbHelper;
        this.notificationHelper = new NotificationHelper(context);
        this.calendarManager = new CalendarManager(context);
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_booking_request, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Booking booking = bookings.get(position);

        holder.tvClientName.setText("Client: " + booking.getClientName());
        holder.tvDate.setText("Date: " + booking.getDate());

        String status = booking.getStatus();
        if ("pending".equals(status)) {
            holder.tvStatus.setText("En attente");
            holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_orange_dark));
        } else if ("confirmed".equals(status)) {
            holder.tvStatus.setText("Confirmée");
            holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
        } else if ("rejected".equals(status)) {
            holder.tvStatus.setText("Rejetée");
            holder.tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_red_dark));
        }

        final int bookingId = booking.getId();

        holder.btnConfirm.setOnClickListener(v -> {
            if (dbHelper.updateBookingStatus(bookingId, "confirmed")) {
                Toast.makeText(context, "Réservation confirmée", Toast.LENGTH_SHORT).show();
                
                // Send notification to client
                notificationHelper.notifyBookingConfirmed(
                        booking.getSpaceName(),
                        booking.getDate(),
                        booking.getStartTime()
                );
                
                // Add event to calendar
                try {
                    calendarManager.addBookingToCalendar(
                            booking.getSpaceName(),
                            booking.getClientName(),
                            booking.getDate(),
                            booking.getStartTime(),
                            booking.getEndTime(),
                            "Coworking Space"
                    );
                } catch (Exception e) {
                    e.printStackTrace();
                }
                
                notifyItemChanged(position);
            }
        });

        holder.btnReject.setOnClickListener(v -> {
            if (dbHelper.updateBookingStatus(bookingId, "rejected")) {
                Toast.makeText(context, "Réservation rejetée", Toast.LENGTH_SHORT).show();
                
                // Send rejection notification
                notificationHelper.notifyBookingRejected(
                        booking.getSpaceName(),
                        booking.getDate()
                );
                
                notifyItemChanged(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return bookings != null ? bookings.size() : 0;
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {
        TextView tvClientName, tvDate, tvStatus;
        Button btnConfirm, btnReject;

        BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            tvClientName = itemView.findViewById(R.id.tv_client_name);
            tvDate = itemView.findViewById(R.id.tv_booking_status);
            tvStatus = itemView.findViewById(R.id.tv_space_name);
            btnConfirm = itemView.findViewById(R.id.btn_accept_booking);
            btnReject = itemView.findViewById(R.id.btn_refuse_booking);
        }
    }
}
