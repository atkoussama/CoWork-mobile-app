package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.database.DBHelper;
import com.example.myapplication.model.User;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword;
    private Button btnLogin;
    private DBHelper dbHelper;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Apply saved language
        SharedPreferences prefs = getSharedPreferences("CoworkingApp", MODE_PRIVATE);
        String appLanguage = prefs.getString("appLanguage", "fr");
        setAppLanguage(appLanguage);

        try {
            // Initialize database
            dbHelper = new DBHelper(this);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Erreur d'initialisation: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            return;
        }

        // Si déjà connecté => aller directement à MainActivity
        boolean isLoggedIn = prefs.getBoolean("isLoggedIn", false);
        if (isLoggedIn) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);

        findViewById(R.id.tv_register).setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });

        btnLogin.setOnClickListener(v -> doLogin());
    }

    private void doLogin() {
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Email et mot de passe obligatoires", Toast.LENGTH_SHORT).show();
            return;
        }

        btnLogin.setEnabled(false);

        executor.execute(() -> {
            try {
                // Query database for user
                User user = dbHelper.loginUser(email, password);

                runOnUiThread(() -> btnLogin.setEnabled(true));

                if (user == null) {
                    runOnUiThread(() ->
                            Toast.makeText(LoginActivity.this, "Identifiants incorrects", Toast.LENGTH_LONG).show()
                    );
                    return;
                }

                // Sauvegarder session
                SharedPreferences prefs = getSharedPreferences("CoworkingApp", MODE_PRIVATE);
                prefs.edit()
                        .putBoolean("isLoggedIn", true)
                        .putInt("userId", user.getId())
                        .putString("userName", user.getName())
                        .putString("userRole", user.getRole())
                        .putString("userEmail", user.getEmail())
                        .apply();

                // Aller à Main
                runOnUiThread(() -> {
                    Toast.makeText(LoginActivity.this, "Connexion réussie", Toast.LENGTH_SHORT).show();
                    Intent i = new Intent(LoginActivity.this, MainActivity.class);
                    startActivity(i);
                    finish();
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    btnLogin.setEnabled(true);
                    Toast.makeText(LoginActivity.this, "Erreur: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }

    private void setAppLanguage(String languageCode) {
        Locale locale = new Locale(languageCode);
        Locale.setDefault(locale);
        
        Configuration config = getResources().getConfiguration();
        config.setLocale(locale);
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            createConfigurationContext(config);
        }
        
        getResources().updateConfiguration(config, getResources().getDisplayMetrics());
    }
}
