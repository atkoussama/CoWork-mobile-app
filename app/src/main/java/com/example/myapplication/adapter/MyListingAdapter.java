package com.example.myapplication.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.example.myapplication.EditListingActivity;
import com.example.myapplication.R;
import com.example.myapplication.database.DBHelper;
import com.example.myapplication.model.Booking;
import com.example.myapplication.model.Space;

import java.util.List;

public class MyListingAdapter extends ArrayAdapter<Space> {

    private Context context;
    private List<Space> spaces;
    private DBHelper dbHelper;
    private int userId;

    public MyListingAdapter(Context context, List<Space> spaces, DBHelper dbHelper) {
        super(context, 0, spaces);
        this.context = context;
        this.spaces = spaces;
        this.dbHelper = dbHelper;
        this.userId = -1;
    }

    public MyListingAdapter(Context context, List<Space> spaces, DBHelper dbHelper, int userId) {
        super(context, 0, spaces);
        this.context = context;
        this.spaces = spaces;
        this.dbHelper = dbHelper;
        this.userId = userId;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        try {
            if (convertView == null) {
                convertView = LayoutInflater.from(context).inflate(R.layout.item_my_listing, parent, false);
            }

            Space space = spaces.get(position);

            TextView tvSpaceName = convertView.findViewById(R.id.tv_my_listing_name);
            TextView tvSpaceType = convertView.findViewById(R.id.tv_my_listing_type);
            TextView tvSpacePrice = convertView.findViewById(R.id.tv_my_listing_price);
            TextView tvRequestCount = convertView.findViewById(R.id.tv_request_count);
            LinearLayout llRequests = convertView.findViewById(R.id.ll_requests);
            LinearLayout llMainContent = convertView.findViewById(R.id.ll_main_content);
            Button btnEditListing = convertView.findViewById(R.id.btn_edit_my_listing);

            if (tvSpaceName != null) tvSpaceName.setText(space.getName());
            if (tvSpaceType != null) tvSpaceType.setText("Type: " + space.getType());
            if (tvSpacePrice != null) tvSpacePrice.setText("Prix: " + space.getPrice());

            // Add click listener to open EditListingActivity
            if (llMainContent != null) {
                final int spaceId = space.getId();
                llMainContent.setOnClickListener(v -> {
                    Intent intent = new Intent(context, EditListingActivity.class);
                    intent.putExtra("spaceId", spaceId);
                    context.startActivity(intent);
                });
            }

            // Edit button click listener
            if (btnEditListing != null) {
                final int spaceId = space.getId();
                btnEditListing.setOnClickListener(v -> {
                    Intent intent = new Intent(context, EditListingActivity.class);
                    intent.putExtra("space_id", spaceId);
                    context.startActivity(intent);
                });
            }

            // Get booking requests for this space
            List<Booking> bookings = dbHelper.getBookingsForSpace(space.getId());
            
            if (tvRequestCount != null) {
                tvRequestCount.setText("Demandes de réservation: " + bookings.size());
            }

            // Display requests
            if (llRequests != null) {
                llRequests.removeAllViews();
                for (Booking booking : bookings) {
                    try {
                        View requestView = LayoutInflater.from(context).inflate(R.layout.item_booking_request, llRequests, false);
                        
                        TextView tvClientName = requestView.findViewById(R.id.tv_client_name);
                        TextView tvDate = requestView.findViewById(R.id.tv_space_name);
                        TextView tvStatus = requestView.findViewById(R.id.tv_booking_status);
                        Button btnConfirm = requestView.findViewById(R.id.btn_accept_booking);
                        Button btnReject = requestView.findViewById(R.id.btn_refuse_booking);

                        if (tvClientName != null) tvClientName.setText("Client: " + booking.getClientName());
                        if (tvDate != null) tvDate.setText(booking.getDate() + " " + booking.getStartTime());
                        
                        if (tvStatus != null) {
                            String status = booking.getStatus();
                            if ("pending".equals(status)) {
                                tvStatus.setText("En attente");
                                tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_orange_dark));
                            } else if ("confirmed".equals(status)) {
                                tvStatus.setText("Confirmée");
                                tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_green_dark));
                            } else if ("rejected".equals(status)) {
                                tvStatus.setText("Rejetée");
                                tvStatus.setTextColor(context.getResources().getColor(android.R.color.holo_red_dark));
                            }
                        }

                        // Set button listeners
                        final int bookingId = booking.getId();
                        
                        if (btnConfirm != null) {
                            btnConfirm.setOnClickListener(v -> {
                                if (dbHelper.updateBookingStatus(bookingId, "confirmed")) {
                                    Toast.makeText(context, "Réservation confirmée", Toast.LENGTH_SHORT).show();
                                    notifyDataSetChanged();
                                }
                            });
                        }
                        
                        if (btnReject != null) {
                            btnReject.setOnClickListener(v -> {
                                if (dbHelper.updateBookingStatus(bookingId, "rejected")) {
                                    Toast.makeText(context, "Réservation rejetée", Toast.LENGTH_SHORT).show();
                                    notifyDataSetChanged();
                                }
                            });
                        }

                        llRequests.addView(requestView);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }

            return convertView;
        } catch (Exception e) {
            e.printStackTrace();
            return convertView;
        }
    }
}
