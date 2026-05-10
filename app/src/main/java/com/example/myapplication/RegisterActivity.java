package com.example.myapplication;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.database.DBHelper;
import com.example.myapplication.model.User;

public class RegisterActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPhone, etPassword;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Initialize database
        dbHelper = new DBHelper(this);

        etName = findViewById(R.id.et_name);
        etEmail = findViewById(R.id.et_email);
        etPhone = findViewById(R.id.et_phone);
        etPassword = findViewById(R.id.et_password);
        Button btnRegister = findViewById(R.id.btn_register);
        TextView tvLogin = findViewById(R.id.tv_login);

        btnRegister.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String password = etPassword.getText().toString();
            
            // Tous les utilisateurs sont à la fois Client et Prestataire
            String role = "Client/Prestataire";
            
            // Validation
            if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
                Toast.makeText(this, "Veuillez remplir tous les champs obligatoires", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Email invalide", Toast.LENGTH_SHORT).show();
                return;
            }

            if (password.length() < 4) {
                Toast.makeText(this, "Le mot de passe doit avoir au moins 4 caractères", Toast.LENGTH_SHORT).show();
                return;
            }

            // Check if email already exists
            if (dbHelper.emailExists(email)) {
                Toast.makeText(this, "Cet email est déjà utilisé", Toast.LENGTH_SHORT).show();
                return;
            }

            // Register user
            User newUser = new User(name, email, phone, password, role);
            boolean success = dbHelper.registerUser(newUser);

            if (success) {
                // Get the registered user's ID and save to SharedPreferences
                User registeredUser = dbHelper.loginUser(email, password);
                if (registeredUser != null) {
                    SharedPreferences prefs = getSharedPreferences("CoworkingApp", MODE_PRIVATE);
                    prefs.edit()
                            .putBoolean("isLoggedIn", true)
                            .putInt("userId", registeredUser.getId())
                            .putString("userName", registeredUser.getName())
                            .putString("userRole", registeredUser.getRole())
                            .putString("userEmail", registeredUser.getEmail())
                            .apply();
                }
                Toast.makeText(this, "Inscription réussie ! Vous pouvez maintenant vous connecter", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Erreur lors de l'inscription", Toast.LENGTH_SHORT).show();
            }
        });

        tvLogin.setOnClickListener(v -> finish());
    }
}