package com.example.myapplication.adapter;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.bumptech.glide.Glide;
import com.example.myapplication.R;
import com.example.myapplication.SpaceDetailActivity;
import com.example.myapplication.database.DBHelper;
import com.example.myapplication.model.Space;

import java.util.List;

public class SpaceAdapter extends ArrayAdapter<Space> {

    private Context context;
    private List<Space> spaces;
    private DBHelper dbHelper;

    public SpaceAdapter(Context context, List<Space> spaces) {
        super(context, 0, spaces);
        this.context = context;
        this.spaces = spaces;
        this.dbHelper = new DBHelper(context);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_space, parent, false);
        }

        Space space = spaces.get(position);

        TextView tvSpaceName = convertView.findViewById(R.id.tv_space_name);
        TextView tvSpacePrice = convertView.findViewById(R.id.tv_space_price);
        TextView tvSpaceLocation = convertView.findViewById(R.id.tv_space_location);
        com.google.android.material.chip.Chip chipType = convertView.findViewById(R.id.chip_type);
        ImageView ivSpaceImage = convertView.findViewById(R.id.iv_space_image);
        Button btnViewDetails = convertView.findViewById(R.id.btn_view_details);

        if (tvSpaceName != null) tvSpaceName.setText(space.getName());
        if (chipType != null) chipType.setText(space.getType());
        if (tvSpacePrice != null) tvSpacePrice.setText(space.getPrice());
        if (tvSpaceLocation != null) tvSpaceLocation.setText("📍 " + space.getLocation());

        // Load first image for space if available
        if (ivSpaceImage != null) {
            List<String> images = dbHelper.getSpaceImages(space.getId());
            Log.d("SpaceAdapter", "Space " + space.getId() + " has " + (images == null ? 0 : images.size()) + " images");
            if (images != null && !images.isEmpty()) {
                try {
                    Uri imageUri = Uri.parse(images.get(0));
                    Log.d("SpaceAdapter", "Loading image: " + imageUri.toString());
                    Glide.with(context)
                        .load(imageUri)
                        .placeholder(R.drawable.placeholder_space)
                        .error(R.drawable.placeholder_space)
                        .centerCrop()
                        .into(ivSpaceImage);
                } catch (Exception e) {
                    Log.e("SpaceAdapter", "Error loading image", e);
                    Glide.with(context)
                        .load(R.drawable.placeholder_space)
                        .into(ivSpaceImage);
                }
            } else {
                Log.d("SpaceAdapter", "No images for space " + space.getId() + ", loading placeholder");
                Glide.with(context)
                    .load(R.drawable.placeholder_space)
                    .into(ivSpaceImage);
            }
        }

        // View Details button click listener
        if (btnViewDetails != null) {
            btnViewDetails.setOnClickListener(v -> {
                Intent intent = new Intent(context, SpaceDetailActivity.class);
                intent.putExtra("space_id", space.getId());
                context.startActivity(intent);
            });
        }

        return convertView;
    }
}
