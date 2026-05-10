package com.example.myapplication;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.exifinterface.media.ExifInterface;
import androidx.fragment.app.Fragment;

import com.example.myapplication.database.DBHelper;
import com.example.myapplication.model.User;
import com.google.android.material.card.MaterialCardView;

import java.util.Locale;
import java.io.InputStream;

public class ProfileFragment extends Fragment {
    private static final String TAG = "ProfileFragment";

    private TextView tvUserName;
    private TextView tvUserEmail;
    private TextView tvUserPhone;
    private ImageView ivProfilePic;
    private MaterialCardView cvAvatar;
    private Button btnLogout;
    private Button btnEditProfile;
    private Spinner spinnerLanguage;
    private DBHelper dbHelper;
    private ActivityResultLauncher<String> getImage;

    public ProfileFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Initialize the image picker launcher
        getImage = registerForActivityResult(new ActivityResultContracts.GetContent(), result -> {
            if (result != null) {
                loadProfilePictureFromUri(result);
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "onResume called - reloading user profile");
        // Reload user profile when returning from EditProfileActivity
        if (dbHelper != null) {
            loadUserProfile();
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView called");
        View view = null;
        
        try {
            view = inflater.inflate(R.layout.fragment_profile, container, false);
            Log.d(TAG, "Layout inflated successfully");
            
            if (view == null) {
                Log.e(TAG, "FATAL: View is null after inflation");
                return view;
            }
            
            // Initialize database first
            if (getContext() != null) {
                dbHelper = new DBHelper(getContext());
                Log.d(TAG, "Database initialized");
            } else {
                Log.e(TAG, "Context is null - cannot initialize database");
            }

            // Initialize views
            initializeViews(view);
            
            // Load and display user information
            loadUserProfile();
            Log.d(TAG, "User profile loaded");

            // Setup language spinner
            setupLanguageSpinner();
            Log.d(TAG, "Language spinner setup complete");

            // Set logout button click listener
            if (btnLogout != null) {
                btnLogout.setOnClickListener(v -> {
                    Log.d(TAG, "Logout button clicked");
                    logout();
                });
                Log.d(TAG, "Logout button listener attached");
            } else {
                Log.w(TAG, "Logout button is null - cannot attach listener");
            }

            // Set edit profile button click listener
            if (btnEditProfile != null) {
                btnEditProfile.setOnClickListener(v -> {
                    Log.d(TAG, "Edit profile button clicked");
                    Intent editIntent = new Intent(getActivity(), EditProfileActivity.class);
                    startActivity(editIntent);
                });
            }
            
        } catch (Exception e) {
            Log.e(TAG, "CRITICAL ERROR in onCreateView: " + e.getMessage(), e);
            e.printStackTrace();
            if (getContext() != null) {
                Toast.makeText(getContext(), "Erreur profile: " + e.getLocalizedMessage(), Toast.LENGTH_LONG).show();
            }
        }

        return view;
    }
    
    private void initializeViews(View view) {
        try {
            Log.d(TAG, "Initializing views...");
            
            tvUserName = view.findViewById(R.id.tv_user_name);
            if (tvUserName == null) Log.w(TAG, "WARNING: tv_user_name not found");
            
            tvUserEmail = view.findViewById(R.id.tv_user_email);
            if (tvUserEmail == null) Log.w(TAG, "WARNING: tv_user_email not found");
            
            tvUserPhone = view.findViewById(R.id.tv_user_phone);
            if (tvUserPhone == null) Log.w(TAG, "WARNING: tv_user_phone not found");
            
            ivProfilePic = view.findViewById(R.id.iv_profile_pic);
            if (ivProfilePic == null) Log.w(TAG, "WARNING: iv_profile_pic not found");
            
            cvAvatar = view.findViewById(R.id.cv_avatar);
            if (cvAvatar != null) {
                cvAvatar.setOnClickListener(v -> openImagePicker());
            }
            
            spinnerLanguage = view.findViewById(R.id.spinner_language);
            if (spinnerLanguage == null) Log.w(TAG, "WARNING: spinner_language not found");
            
            btnLogout = view.findViewById(R.id.btn_logout);
            if (btnLogout == null) Log.w(TAG, "WARNING: btn_logout not found");

            btnEditProfile = view.findViewById(R.id.btn_edit_profile);
            if (btnEditProfile == null) Log.w(TAG, "WARNING: btn_edit_profile not found");
            
            Log.d(TAG, "Views initialized");
        } catch (Exception e) {
            Log.e(TAG, "ERROR initializing views: " + e.getMessage(), e);
        }
    }

    private void loadUserProfile() {
        try {
            Log.d(TAG, "loadUserProfile() started");
            
            Context context = getContext();
            if (context == null) {
                Log.e(TAG, "CRITICAL: Context is null in loadUserProfile");
                return;
            }
            
            if (dbHelper == null) {
                Log.e(TAG, "CRITICAL: DBHelper is null");
                return;
            }
            
            // Get logged-in user email from SharedPreferences
            SharedPreferences prefs = context.getSharedPreferences("CoworkingApp", 0);
            String userEmail = prefs.getString("userEmail", "");
            Log.d(TAG, "Retrieved user email from prefs: " + (userEmail.isEmpty() ? "EMPTY" : "valid"));

            if (userEmail.isEmpty()) {
                Log.w(TAG, "User email is empty");
                if (tvUserName != null) tvUserName.setText("Non connecté");
                return;
            }

            // Get user from database
            User user = dbHelper.getUserByEmail(userEmail);
            Log.d(TAG, "Database query returned: " + (user == null ? "NULL user object" : "valid User"));
            
            if (user != null) {
                Log.d(TAG, "Setting user data - Name: " + user.getName());
                
                if (tvUserName != null) {
                    tvUserName.setText(user.getName());
                } else {
                    Log.w(TAG, "tvUserName is null - cannot set text");
                }
                
                if (tvUserEmail != null) {
                    tvUserEmail.setText(user.getEmail());
                } else {
                    Log.w(TAG, "tvUserEmail is null - cannot set text");
                }
                
                if (tvUserPhone != null) {
                    String phone = user.getPhone() != null && !user.getPhone().isEmpty() ? user.getPhone() : "Non spécifié";
                    tvUserPhone.setText(phone);
                } else {
                    Log.w(TAG, "tvUserPhone is null - cannot set text");
                }
                
                // Load saved profile picture
                loadProfilePictureUrl(user.getProfilePicUrl());
                
                Log.d(TAG, "User data set successfully");
            } else {
                Log.w(TAG, "User not found in database");
            }
        } catch (Exception e) {
            Log.e(TAG, "ERROR in loadUserProfile: " + e.getMessage(), e);
            Context context = getContext();
            if (context != null) {
                Toast.makeText(context, "Erreur profile: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    private void loadProfilePictureUrl(String url) {
        try {
            if (ivProfilePic == null) return;
            if (url != null && !url.isEmpty()) {
                Glide.with(this)
                        .load(url)
                        .placeholder(R.drawable.placeholder_user)
                        .error(R.drawable.placeholder_user)
                        .circleCrop()
                        .into(ivProfilePic);
            } else {
                ivProfilePic.setImageResource(R.drawable.placeholder_user);
            }
        } catch (Exception e) {
            Log.d(TAG, "No profile picture URL: " + e.getMessage());
        }
    }

    private void setupLanguageSpinner() {
        try {
            Log.d(TAG, "setupLanguageSpinner() started");
            
            Context context = getContext();
            if (context == null) {
                Log.e(TAG, "Context is null in setupLanguageSpinner");
                return;
            }
            
            if (spinnerLanguage == null) {
                Log.e(TAG, "spinnerLanguage is null");
                return;
            }
            
            String[] languages = {"Français", "English"};
            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                context, 
                android.R.layout.simple_spinner_item, 
                languages
            );
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerLanguage.setAdapter(adapter);
            Log.d(TAG, "Spinner adapter set");

            // Get current language
            String currentLanguage = getAppLanguage();
            Log.d(TAG, "Current language: " + currentLanguage);
            
            if ("en".equals(currentLanguage)) {
                spinnerLanguage.setSelection(1, false);
                Log.d(TAG, "Set spinner to English");
            } else {
                spinnerLanguage.setSelection(0, false);
                Log.d(TAG, "Set spinner to French");
            }

            // Set language change listener
            spinnerLanguage.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                    try {
                        Log.d(TAG, "Language selection changed to position: " + position);
                        String selectedLanguage = position == 0 ? "fr" : "en";
                        String current = getAppLanguage();
                        if (!selectedLanguage.equals(current)) {
                            Log.d(TAG, "Language changed from " + current + " to " + selectedLanguage);
                            changeLanguage(selectedLanguage);
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "ERROR in onItemSelected: " + e.getMessage(), e);
                    }
                }

                @Override
                public void onNothingSelected(android.widget.AdapterView<?> parent) {
                    Log.d(TAG, "Nothing selected in spinner");
                }
            });
            
            Log.d(TAG, "Language spinner setup complete");
        } catch (Exception e) {
            Log.e(TAG, "ERROR in setupLanguageSpinner: " + e.getMessage(), e);
        }
    }

    private String getAppLanguage() {
        try {
            Context context = getContext();
            if (context == null) {
                Log.w(TAG, "Context is null in getAppLanguage - returning default");
                return "fr";
            }
            SharedPreferences prefs = context.getSharedPreferences("CoworkingApp", 0);
            String language = prefs.getString("appLanguage", "fr");
            Log.d(TAG, "getAppLanguage: " + language);
            return language;
        } catch (Exception e) {
            Log.e(TAG, "ERROR in getAppLanguage: " + e.getMessage(), e);
            return "fr";
        }
    }

    private void changeLanguage(String languageCode) {
        try {
            Log.d(TAG, "changeLanguage called with: " + languageCode);
            
            Context context = getContext();
            android.app.Activity activity = getActivity();
            
            if (context == null || activity == null) {
                Log.e(TAG, "Context or Activity is null in changeLanguage");
                return;
            }
            
            // Save language preference
            SharedPreferences prefs = context.getSharedPreferences("CoworkingApp", 0);
            prefs.edit().putString("appLanguage", languageCode).apply();
            Log.d(TAG, "Language preference saved: " + languageCode);

            // Restart the app to apply changes
            Toast.makeText(context, "Langue changée - redémarrage...", Toast.LENGTH_SHORT).show();
            
            // Restart MainActivity
            Intent intent = new Intent(activity, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            activity.finish();
            Log.d(TAG, "App restarting with new language");
        } catch (Exception e) {
            Log.e(TAG, "ERROR in changeLanguage: " + e.getMessage(), e);
            Context context = getContext();
            if (context != null) {
                Toast.makeText(context, "Erreur: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    private void logout() {
        try {
            Log.d(TAG, "logout() called");
            
            Context context = getContext();
            android.app.Activity activity = getActivity();
            
            if (context == null || activity == null) {
                Log.e(TAG, "Context or Activity is null in logout");
                return;
            }
            
            // Clear SharedPreferences
            SharedPreferences prefs = context.getSharedPreferences("CoworkingApp", 0);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putBoolean("isLoggedIn", false);
            editor.putString("userEmail", "");
            editor.apply();
            Log.d(TAG, "SharedPreferences cleared");

            // Show toast message
            Toast.makeText(context, "Déconnecté", Toast.LENGTH_SHORT).show();

            // Start LoginActivity
            Intent intent = new Intent(activity, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            activity.finish();
            Log.d(TAG, "Redirecting to LoginActivity");
        } catch (Exception e) {
            Log.e(TAG, "ERROR in logout: " + e.getMessage(), e);
            Context context = getContext();
            if (context != null) {
                Toast.makeText(context, "Erreur logout: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    private void openImagePicker() {
        getImage.launch("image/*");
    }
    private void loadProfilePictureFromUri(Uri uri) {
        try {
            Context context = getContext();
            if (context == null) {
                Toast.makeText(context, "Context is null", Toast.LENGTH_SHORT).show();
                return;
            }

            SharedPreferences prefs = context.getSharedPreferences("CoworkingApp", Context.MODE_PRIVATE);
            int userId = prefs.getInt("userId", -1);

            if (userId == -1) {
                Toast.makeText(context, "User not logged in", Toast.LENGTH_SHORT).show();
                return;
            }

            Bitmap bitmap = loadBitmapWithCorrectOrientation(context, uri);
            if (bitmap == null) {
                Toast.makeText(context, "Image invalide", Toast.LENGTH_SHORT).show();
                return;
            }

            Bitmap scaled = scaleBitmap(bitmap, 512);
            String base64 = bitmapToBase64(scaled);
            new Thread(() -> {
                String url = dbHelper.updateUserProfilePicture(userId, base64);
                if (getActivity() == null) return;
                getActivity().runOnUiThread(() -> {
                    if (url != null && url.startsWith("ERROR:")) {
                        Toast.makeText(context, url, Toast.LENGTH_LONG).show();
                        return;
                    }
                    if (url != null && !url.isEmpty()) {
                        loadProfilePictureUrl(url);
                        Toast.makeText(context, "Photo de profil mise a jour", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, "Erreur lors de l'upload", Toast.LENGTH_SHORT).show();
                    }
                });
            }).start();
        } catch (Exception e) {
            Log.e(TAG, "ERROR loading profile picture: " + e.getMessage(), e);
            Context context = getContext();
            if (context != null) {
                Toast.makeText(context, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private String bitmapToBase64(Bitmap bitmap) {
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 75, baos);
        byte[] bytes = baos.toByteArray();
        return Base64.encodeToString(bytes, Base64.NO_WRAP);
    }

    private Bitmap scaleBitmap(Bitmap bitmap, int maxSize) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int maxDim = Math.max(width, height);
        if (maxDim <= maxSize) {
            return bitmap;
        }
        float ratio = maxSize / (float) maxDim;
        int newWidth = Math.round(width * ratio);
        int newHeight = Math.round(height * ratio);
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true);
    }

    private Bitmap loadBitmapWithCorrectOrientation(Context context, Uri uri) {
        InputStream imageStream = null;
        InputStream exifStream = null;
        try {
            exifStream = context.getContentResolver().openInputStream(uri);
            ExifInterface exif = exifStream != null ? new ExifInterface(exifStream) : null;
            int orientation = exif != null
                    ? exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_UNDEFINED)
                    : ExifInterface.ORIENTATION_UNDEFINED;

            imageStream = context.getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(imageStream);
            if (bitmap == null) return null;

            Matrix matrix = new Matrix();
            if (orientation == ExifInterface.ORIENTATION_ROTATE_90) {
                matrix.postRotate(90);
            } else if (orientation == ExifInterface.ORIENTATION_ROTATE_180) {
                matrix.postRotate(180);
            } else if (orientation == ExifInterface.ORIENTATION_ROTATE_270) {
                matrix.postRotate(270);
            } else {
                return bitmap;
            }

            return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
        } catch (Exception e) {
            Log.e(TAG, "ERROR reading image orientation: " + e.getMessage(), e);
            return null;
        } finally {
            try { if (imageStream != null) imageStream.close(); } catch (Exception ignored) {}
            try { if (exifStream != null) exifStream.close(); } catch (Exception ignored) {}
        }
    }
}

















