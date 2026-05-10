package com.example.myapplication;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.myapplication.database.DBHelper;
import com.example.myapplication.model.Space;

import java.util.ArrayList;
import java.util.List;

public class EditListingActivity extends AppCompatActivity {

    private EditText etName, etLocation, etDescription, etPrice, etType, etMaxPersons;
    private Button btnSave, btnCancel, btnDeleteListing, btnAddImages;
    private LinearLayout llImagesContainer;
    private DBHelper dbHelper;
    private int spaceId;
    private Space space;
    private List<String> currentImages = new ArrayList<>();
    private List<Uri> newImages = new ArrayList<>();
    private static final int MAX_IMAGES = 5;
    private static final int REQUEST_CODE_IMAGES = 102;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_listing);

        dbHelper = new DBHelper(this);

        // Get space ID from intent
        Intent intent = getIntent();
        spaceId = intent.getIntExtra("space_id", -1);

        if (spaceId == -1) {
            Toast.makeText(this, "Erreur: Espace non trouvé", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Load space data from database
        space = dbHelper.getSpaceObjectById(spaceId);
        if (space == null) {
            Toast.makeText(this, "Espace non trouvé", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize views
        etName = findViewById(R.id.et_edit_listing_name);
        etLocation = findViewById(R.id.et_edit_listing_location);
        etDescription = findViewById(R.id.et_edit_listing_description);
        etPrice = findViewById(R.id.et_edit_listing_price);
        etType = findViewById(R.id.et_edit_listing_type);
        etMaxPersons = findViewById(R.id.et_edit_listing_max_persons);
        llImagesContainer = findViewById(R.id.ll_images_container);
        btnAddImages = findViewById(R.id.btn_add_images);
        btnSave = findViewById(R.id.btn_save_listing);
        btnCancel = findViewById(R.id.btn_cancel_listing);
        btnDeleteListing = findViewById(R.id.btn_delete_listing);

        // Populate fields with current data
        etName.setText(space.getName());
        etLocation.setText(space.getLocation());
        etDescription.setText(space.getDescription());
        etPrice.setText(space.getPrice());
        etType.setText(space.getType());
        etMaxPersons.setText(String.valueOf(space.getMaxPersons()));

        // Load and display images
        currentImages = dbHelper.getSpaceImages(spaceId);
        displayImages();

        // Add images button
        if (btnAddImages != null) {
            btnAddImages.setOnClickListener(v -> selectImages());
        }

        // Save button
        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String location = etLocation.getText().toString().trim();
            String description = etDescription.getText().toString().trim();
            String price = etPrice.getText().toString().trim();
            String type = etType.getText().toString().trim();
            String maxPersons = etMaxPersons.getText().toString().trim();

            if (name.isEmpty() || location.isEmpty() || description.isEmpty() || price.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // Update in database
            dbHelper.updateSpace(spaceId, name, location, description, price, type, 
                    maxPersons.isEmpty() ? 1 : Integer.parseInt(maxPersons));

            // Add new images if selected
            if (!newImages.isEmpty()) {
                for (Uri imageUri : newImages) {
                    dbHelper.addSpaceImage(spaceId, imageUri.toString());
                }
            }

            Toast.makeText(this, "Listing updated successfully", Toast.LENGTH_SHORT).show();
            finish();
        });

        // Cancel button
        btnCancel.setOnClickListener(v -> finish());

        // Delete button
        btnDeleteListing.setOnClickListener(v -> {
            dbHelper.deleteSpace(spaceId);
            Toast.makeText(this, "Listing deleted", Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    private void selectImages() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("image/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(Intent.createChooser(intent, "Select Images"), REQUEST_CODE_IMAGES);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == REQUEST_CODE_IMAGES && resultCode == RESULT_OK && data != null) {
            newImages.clear();
            
            if (data.getClipData() != null) {
                // Multiple images selected
                int count = data.getClipData().getItemCount();
                int maxToAdd = Math.max(0, MAX_IMAGES - currentImages.size());
                int toAdd = Math.min(count, maxToAdd);
                
                if (toAdd == 0) {
                    Toast.makeText(this, "Maximum " + MAX_IMAGES + " images allowed", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                for (int i = 0; i < toAdd; i++) {
                    Uri imageUri = data.getClipData().getItemAt(i).getUri();
                    newImages.add(imageUri);
                }
            } else if (data.getData() != null) {
                // Single image selected
                newImages.add(data.getData());
            }
            
            Toast.makeText(this, newImages.size() + " image(s) selected", Toast.LENGTH_SHORT).show();
            displayImages();
        }
    }

    private void displayImages() {
        if (llImagesContainer == null) return;
        
        llImagesContainer.removeAllViews();
        
        // Display existing images
        for (String imageUri : currentImages) {
            addImageView(imageUri, true);
        }
        
        // Display new images
        for (Uri imageUri : newImages) {
            addImageView(imageUri.toString(), false);
        }
    }

    private void addImageView(String imageUri, boolean isExisting) {
        ImageView iv = new ImageView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(150, 150);
        params.setMargins(8, 8, 8, 8);
        iv.setLayoutParams(params);
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        
        Glide.with(this)
            .load(imageUri)
            .placeholder(R.drawable.placeholder_space)
            .error(R.drawable.placeholder_space)
            .into(iv);
        
        llImagesContainer.addView(iv);
    }
}
