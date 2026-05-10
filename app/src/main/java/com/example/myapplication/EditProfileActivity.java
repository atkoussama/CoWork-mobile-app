package com.example.myapplication;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.database.DBHelper;
import com.example.myapplication.model.User;

public class EditProfileActivity extends AppCompatActivity {

    private EditText etName;
    private EditText etPhone;
    private Button btnSave;
    private Button btnCancel;
    private DBHelper dbHelper;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        dbHelper = new DBHelper(this);

        // Get logged-in user email
        SharedPreferences prefs = getSharedPreferences("CoworkingApp", 0);
        userEmail = prefs.getString("userEmail", "");

        // Initialize views
        etName = findViewById(R.id.et_edit_name);
        etPhone = findViewById(R.id.et_edit_phone);
        btnSave = findViewById(R.id.btn_save_profile);
        btnCancel = findViewById(R.id.btn_cancel_edit);

        // Load current user data
        User user = dbHelper.getUserByEmail(userEmail);
        if (user != null) {
            etName.setText(user.getName());
            etPhone.setText(user.getPhone() != null ? user.getPhone() : "");
        }

        // Save button click listener
        btnSave.setOnClickListener(v -> {
            String newName = etName.getText().toString().trim();
            String newPhone = etPhone.getText().toString().trim();

            if (newName.isEmpty()) {
                Toast.makeText(this, "Name cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }

            // Update in database
            dbHelper.updateUserProfile(userEmail, newName, newPhone);
            
            Toast.makeText(this, "Profile updated successfully", Toast.LENGTH_SHORT).show();
            finish();
        });

        // Cancel button click listener
        btnCancel.setOnClickListener(v -> finish());
    }
}
