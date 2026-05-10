package com.example.myapplication;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;

import androidx.fragment.app.Fragment;

import com.example.myapplication.adapter.BookingAdapter;
import com.example.myapplication.database.DBHelper;
import com.example.myapplication.model.Booking;

import java.util.ArrayList;
import java.util.List;

public class ReservationsFragment extends Fragment {

    private ListView lvBookings;
    private DBHelper dbHelper;
    private BookingAdapter adapter;

    public ReservationsFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_bookings, container, false);

        lvBookings = view.findViewById(R.id.lv_bookings);
        dbHelper = new DBHelper(getContext());

        // Load bookings/reservations from database
        loadBookings();

        return view;
    }

    private void loadBookings() {
        // Get current user ID from SharedPreferences
        SharedPreferences prefs = getContext().getSharedPreferences("CoworkingApp", 0);
        int currentUserId = prefs.getInt("userId", -1);
        
        if (currentUserId == -1) {
            return;
        }
        
        // Load user's booking requests (as client)
        List<Booking> bookings = dbHelper.getBookingsForClient(currentUserId);
        
        if (adapter == null) {
            adapter = new BookingAdapter(getContext(), bookings, currentUserId);
            lvBookings.setAdapter(adapter);
        } else {
            adapter.clear();
            adapter.addAll(bookings);
            adapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh the list when fragment is resumed
        loadBookings();
    }
}
