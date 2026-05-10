package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.database.DBHelper;

import java.util.ArrayList;
import java.util.List;

public class AddListingActivity extends AppCompatActivity {

    private EditText etName, etPrice, etLocation, etDescription, etPersons;
    private AutoCompleteTextView autoType;
    private Button btnSave, btnSelectImages;
    private DBHelper dbHelper;
    private List<Uri> selectedImages = new ArrayList<>();
    private static final int MAX_IMAGES = 5;
    private static final int REQUEST_CODE_IMAGES = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_listing);

        // Initialize database
        dbHelper = new DBHelper(this);

        // Initialize views
        etName = findViewById(R.id.et_space_name);
        autoType = findViewById(R.id.auto_type);
        etPrice = findViewById(R.id.et_space_price);
        etLocation = findViewById(R.id.et_space_location);
        etDescription = findViewById(R.id.et_space_description);
        etPersons = findViewById(R.id.et_space_persons);
        btnSave = findViewById(R.id.btn_save_listing);
        btnSelectImages = findViewById(R.id.btn_select_images);

        // Setup type dropdown
        String[] types = {"Solo", "Duo", "Team", "Réunion"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, types);
        autoType.setAdapter(adapter);

        btnSelectImages.setOnClickListener(v -> selectImages());
        btnSave.setOnClickListener(v -> saveNewListing());
    }

    private void selectImages() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("image/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(Intent.createChooser(intent, "Sélectionner des images"), REQUEST_CODE_IMAGES);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == REQUEST_CODE_IMAGES && resultCode == RESULT_OK && data != null) {
            selectedImages.clear();
            
            if (data.getClipData() != null) {
                // Multiple images selected
                int count = data.getClipData().getItemCount();
                int toAdd = Math.min(count, MAX_IMAGES);
                Log.d("AddListing", "ClipData detected. Total items: " + count + ", Will add: " + toAdd);
                for (int i = 0; i < toAdd; i++) {
                    Uri imageUri = data.getClipData().getItemAt(i).getUri();
                    selectedImages.add(imageUri);
                    Log.d("AddListing", "Image " + i + " URI: " + imageUri.toString());
                    
                    // Take persistent permission for this URI
                    try {
                        getContentResolver().takePersistableUriPermission(
                            imageUri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                        );
                        Log.d("AddListing", "Took persistent permission for image " + i);
                    } catch (Exception e) {
                        Log.e("AddListing", "Error taking persistent permission", e);
                    }
                }
            } else if (data.getData() != null) {
                // Single image selected
                Uri imageUri = data.getData();
                selectedImages.add(imageUri);
                Log.d("AddListing", "Single image selected. URI: " + imageUri.toString());
                
                // Take persistent permission
                try {
                    getContentResolver().takePersistableUriPermission(
                        imageUri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    );
                    Log.d("AddListing", "Took persistent permission for single image");
                } catch (Exception e) {
                    Log.e("AddListing", "Error taking persistent permission", e);
                }
            }
            
            Log.d("AddListing", "Total images selected: " + selectedImages.size());
        }
    }

    private void saveNewListing() {
        String name = etName.getText().toString().trim();
        String type = autoType.getText().toString().trim();
        String price = etPrice.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String personsStr = etPersons.getText().toString().trim();

        // Validation
        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(type) || TextUtils.isEmpty(price) || 
            TextUtils.isEmpty(location) || TextUtils.isEmpty(personsStr)) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get current user ID from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("CoworkingApp", MODE_PRIVATE);
        int userId = prefs.getInt("userId", -1);

        if (userId == -1) {
            Toast.makeText(this, "Erreur: Utilisateur non trouvé", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int maxPersons = Integer.parseInt(personsStr);
            String priceWithCurrency = price + " DH";

            // Add space to database
            long spaceId = dbHelper.addSpace(name, type, priceWithCurrency, location, userId, description, maxPersons);
            Log.d("AddListing", "Space created with ID: " + spaceId);

            if (spaceId != -1) {
                // Add images if selected
                if (!selectedImages.isEmpty()) {
                    Log.d("AddListing", "Adding " + selectedImages.size() + " images to space " + spaceId);
                    for (Uri imageUri : selectedImages) {
                        long result = dbHelper.addSpaceImage((int)spaceId, imageUri.toString());
                        Log.d("AddListing", "Added image: " + imageUri.toString() + ", Result: " + result);
                    }
                }
                
                Toast.makeText(this, "Annonce ajoutée avec succès !", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Erreur lors de l'ajout de l'annonce", Toast.LENGTH_SHORT).show();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Nombre de personnes invalide", Toast.LENGTH_SHORT).show();
        }
    }
}
