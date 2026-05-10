package com.example.myapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;

import androidx.fragment.app.Fragment;

import com.example.myapplication.database.DBHelper;

public class BookingFragment extends Fragment {

    private ListView lvBookings;
    private DBHelper dbHelper;

    public BookingFragment() {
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
        // Load user bookings from database
        // Will show both pending and confirmed bookings
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh the list when fragment is resumed
        loadBookings();
    }
}
