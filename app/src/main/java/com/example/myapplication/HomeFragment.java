package com.example.myapplication;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;

import androidx.fragment.app.Fragment;

import com.example.myapplication.adapter.SpaceAdapter;
import com.example.myapplication.database.DBHelper;
import com.example.myapplication.model.Space;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {

    private ListView lvSpaces;
    private DBHelper dbHelper;
    private SpaceAdapter adapter;
    private EditText etSearch;
    private Button btnFilter;
    private List<Space> allSpaces = new ArrayList<>();
    private String selectedType = ""; // Empty means "Tous"

    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        lvSpaces = view.findViewById(R.id.lv_spaces);
        etSearch = view.findViewById(R.id.et_search);
        btnFilter = view.findViewById(R.id.btn_filter);
        dbHelper = new DBHelper(getContext());

        // Load all spaces
        loadAllSpaces();

        // Setup search functionality
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters(s.toString(), selectedType);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Setup filter button
        btnFilter.setOnClickListener(v -> showFilterDialog());

        return view;
    }

    private void loadAllSpaces() {
        allSpaces = dbHelper.getAllSpacesAsList();
        dbHelper.debugLogAllImages();  // Debug: log all images in database
        adapter = new SpaceAdapter(getContext(), allSpaces);
        lvSpaces.setAdapter(adapter);

        // Add click listener to open space details
        lvSpaces.setOnItemClickListener((parent, view, position, id) -> {
            Space selectedSpace = allSpaces.get(position);
            Intent intent = new Intent(getContext(), SpaceDetailActivity.class);
            intent.putExtra("space_id", selectedSpace.getId());
            startActivity(intent);
        });
    }

    private void showFilterDialog() {
        String[] types = {getString(R.string.tous), getString(R.string.solo), 
                         getString(R.string.duo), getString(R.string.team), 
                         getString(R.string.reunion)};
        
        int checkedItem = 0;
        if (selectedType.equalsIgnoreCase("Solo")) checkedItem = 1;
        else if (selectedType.equalsIgnoreCase("Duo")) checkedItem = 2;
        else if (selectedType.equalsIgnoreCase("Team")) checkedItem = 3;
        else if (selectedType.equalsIgnoreCase("Réunion")) checkedItem = 4;

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle(getString(R.string.filtrer))
                .setSingleChoiceItems(types, checkedItem, (dialog, which) -> {
                    if (which == 0) {
                        selectedType = "";
                    } else if (which == 1) {
                        selectedType = "Solo";
                    } else if (which == 2) {
                        selectedType = "Duo";
                    } else if (which == 3) {
                        selectedType = "Team";
                    } else if (which == 4) {
                        selectedType = "Réunion";
                    }
                    applyFilters(etSearch.getText().toString(), selectedType);
                    dialog.dismiss();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void applyFilters(String query, String type) {
        List<Space> filteredSpaces = dbHelper.filterSpaces(query, type);
        adapter = new SpaceAdapter(getContext(), filteredSpaces);
        lvSpaces.setAdapter(adapter);
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh the list when fragment is resumed
        loadAllSpaces();
    }
}
