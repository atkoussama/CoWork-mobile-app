package com.example.myapplication;

import android.content.SharedPreferences;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.myapplication.adapter.BookingRequestAdapter;
import com.example.myapplication.adapter.MyListingAdapter;
import com.example.myapplication.database.DBHelper;
import com.example.myapplication.model.Space;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MyListingsFragment extends Fragment {

    private ListView lvListings;
    private ListView lvBookingRequests;
    private FloatingActionButton fabAddListing;
    private DBHelper dbHelper;
    private MyListingAdapter adapter;
    private BookingRequestAdapter bookingRequestAdapter;
    private int userId;

    public MyListingsFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_my_listings, container, false);

        try {
            lvListings = view.findViewById(R.id.lv_my_listings);
            lvBookingRequests = view.findViewById(R.id.lv_booking_requests);
            fabAddListing = view.findViewById(R.id.fab_add_listing);
            dbHelper = new DBHelper(getContext());

            if (lvListings == null || fabAddListing == null) {
                Toast.makeText(getContext(), "Erreur: éléments d'interface non trouvés", Toast.LENGTH_SHORT).show();
                return view;
            }

            // Get userId from SharedPreferences
            SharedPreferences prefs = getContext().getSharedPreferences("CoworkingApp", 0);
            userId = prefs.getInt("userId", -1);

            // Set click listener for FAB
            if (fabAddListing != null) {
                fabAddListing.setOnClickListener(v -> {
                    Intent intent = new Intent(getActivity(), AddListingActivity.class);
                    startActivity(intent);
                });
            }

            // Load listings from database
            loadListings();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }

        return view;
    }

    private void loadListings() {
        try {
            if (userId != -1) {
                // Load booking requests
                loadBookingRequests();
                
                // Get user's listings
                final List<Space> myListings = dbHelper.getSpacesByUserId(userId);
                if (myListings == null || myListings.isEmpty()) {
                    Toast.makeText(getContext(), "Aucune annonce pour le moment", Toast.LENGTH_SHORT).show();
                    return;
                }
                Toast.makeText(getContext(), "Nombre d'annonces: " + myListings.size(), Toast.LENGTH_SHORT).show();
                
                adapter = new MyListingAdapter(getContext(), myListings, dbHelper, userId);
                if (lvListings != null) {
                    lvListings.setAdapter(adapter);

                    // Add click listener to open listing details/edit
                    lvListings.setOnItemClickListener((parent, view, position, id) -> {
                        Space selectedSpace = myListings.get(position);
                        Intent intent = new Intent(getActivity(), EditListingActivity.class);
                        intent.putExtra("space_id", selectedSpace.getId());
                        startActivity(intent);
                    });
                }
            } else {
                Toast.makeText(getContext(), "Erreur: utilisateur non connecté", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "Erreur: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void loadBookingRequests() {
        if (userId == -1) return;
        
        View view = getView();
        if (view == null) return;
        
        TextView tvHeader = view.findViewById(R.id.tv_booking_requests_header);
        List<com.example.myapplication.model.Booking> bookingRequests = dbHelper.getBookingRequestsForProvider(userId);
        List<com.example.myapplication.model.Booking> visibleRequests = new ArrayList<>();
        if (bookingRequests != null) {
            for (com.example.myapplication.model.Booking booking : bookingRequests) {
                if (!"refusee".equalsIgnoreCase(booking.getStatus())) {
                    visibleRequests.add(booking);
                }
            }
        }
        
        if (lvBookingRequests != null) {
            if (visibleRequests.isEmpty()) {
                lvBookingRequests.setVisibility(View.GONE);
                if (tvHeader != null) tvHeader.setVisibility(View.GONE);
            } else {
                lvBookingRequests.setVisibility(View.VISIBLE);
                if (tvHeader != null) tvHeader.setVisibility(View.VISIBLE);
                bookingRequestAdapter = new BookingRequestAdapter(getContext(), visibleRequests, dbHelper);
                lvBookingRequests.setAdapter(bookingRequestAdapter);
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh the list when fragment is resumed
        loadListings();
    }
}

