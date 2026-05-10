package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.myapplication.database.DBHelper;
import com.example.myapplication.model.Space;

import java.util.List;

public class SpaceDetailActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private int spaceId;
    private int spaceSellerId;
    private Space space;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_space_detail);

        dbHelper = new DBHelper(this);

        // Get space ID from intent
        Intent intent = getIntent();
        spaceId = intent.getIntExtra("space_id", -1);

        if (spaceId == -1) {
            Toast.makeText(this, "Erreur: Espace non trouvé", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Load space details from database
        space = dbHelper.getSpaceObjectById(spaceId);
        if (space == null) {
            Toast.makeText(this, "Espace non trouvé", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        spaceSellerId = space.getUserId();

        // Load UI components
        ImageView ivDetailImage = findViewById(R.id.iv_detail_image);
        ImageView ivSellerPicture = findViewById(R.id.iv_seller_picture);
        TextView tvDetailName = findViewById(R.id.tv_detail_name);
        TextView tvDetailLocation = findViewById(R.id.tv_detail_location);
        TextView tvDetailDescription = findViewById(R.id.tv_detail_description);
        TextView tvDetailPrice = findViewById(R.id.tv_detail_price);
        TextView tvDetailType = findViewById(R.id.tv_detail_type);
        TextView tvDetailMaxCapacity = findViewById(R.id.tv_detail_max_capacity);
        TextView tvSellerName = findViewById(R.id.tv_seller_name);
        Button btnBooking = findViewById(R.id.btn_confirm_booking);

        // Set space data
        if (tvDetailName != null) tvDetailName.setText(space.getName());
        if (tvDetailLocation != null) tvDetailLocation.setText(space.getLocation());
        if (tvDetailDescription != null) tvDetailDescription.setText(space.getDescription());
        if (tvDetailPrice != null) tvDetailPrice.setText(space.getPrice());
        if (tvDetailType != null) tvDetailType.setText(space.getType());
        if (tvDetailMaxCapacity != null) tvDetailMaxCapacity.setText(String.valueOf(space.getMaxPersons()));

        // Load first image
        List<String> images = dbHelper.getSpaceImages(spaceId);
        if (images != null && !images.isEmpty()) {
            try {
                Uri imageUri = Uri.parse(images.get(0));
                Glide.with(this)
                    .load(imageUri)
                    .placeholder(R.drawable.placeholder_space)
                    .error(R.drawable.placeholder_space)
                    .centerCrop()
                    .into(ivDetailImage);
            } catch (Exception e) {
                Glide.with(this)
                    .load(R.drawable.placeholder_space)
                    .into(ivDetailImage);
            }
        }

        // Check if current user is the seller
        SharedPreferences prefs = getSharedPreferences("CoworkingApp", 0);
        String userEmail = prefs.getString("userEmail", "");
        int currentUserId = prefs.getInt("userId", -1);

        // Load seller name
        if (tvSellerName != null && dbHelper != null) {
            String sellerName = dbHelper.getUserNameById(spaceSellerId);
            if (sellerName != null && !sellerName.isEmpty()) {
                tvSellerName.setText(sellerName);
            }
        }

        // Load seller profile picture
        if (ivSellerPicture != null) {
            loadSellerProfilePic(ivSellerPicture, spaceSellerId);
        }

        // Booking button click listener
        if (btnBooking != null) {
            btnBooking.setText("Réserver l'espace");
            btnBooking.setOnClickListener(v -> {
                if (currentUserId == -1) {
                    Toast.makeText(this, "Erreur: Utilisateur non trouvé", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                // Check if current user is the space owner
                if (currentUserId == spaceSellerId) {
                    Toast.makeText(this, "Vous ne pouvez pas réserver votre propre espace", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                // Open BookingDetailsActivity to select dates and times
                Intent bookingIntent = new Intent(SpaceDetailActivity.this, BookingDetailsActivity.class);
                bookingIntent.putExtra("space_id", spaceId);
                bookingIntent.putExtra("space_seller_id", spaceSellerId);
                bookingIntent.putExtra("space_name", space.getName());
                startActivity(bookingIntent);
            });
        }
    }
    private void loadSellerProfilePic(ImageView imageView, int userId) {
        try {
            new Thread(() -> {
                com.example.myapplication.model.User user = dbHelper.getUserById(userId);
                runOnUiThread(() -> {
                    String url = user != null ? user.getProfilePicUrl() : "";
                    if (url != null && !url.isEmpty()) {
                        Glide.with(SpaceDetailActivity.this)
                                .load(url)
                                .placeholder(R.drawable.placeholder_user)
                                .error(R.drawable.placeholder_user)
                                .circleCrop()
                                .into(imageView);
                    } else {
                        imageView.setImageResource(R.drawable.placeholder_user);
                    }
                });
            }).start();
        } catch (Exception e) {
            imageView.setImageResource(R.drawable.placeholder_user);
        }
    }
}


