package com.example.myapplication;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import com.example.myapplication.adapter.MessageAdapter;
import com.example.myapplication.database.DBHelper;
import com.example.myapplication.model.Message;

import java.util.ArrayList;
import java.util.List;

public class ChatActivity extends AppCompatActivity {

    private EditText etMessage;
    private ImageButton btnSend;
    private ImageButton btnDeleteChat;
    private ImageView ivChatUserPic;
    private ListView lvMessages;
    private MessageAdapter adapter;
    private DBHelper dbHelper;
    private int currentUserId;
    private int otherUserId;
    private String otherUserName;
    private final List<Message> messageList = new ArrayList<>();
    private final Handler refreshHandler = new Handler(Looper.getMainLooper());
    private final Runnable refreshRunnable = new Runnable() {
        @Override
        public void run() {
            loadMessages();
            refreshHandler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        etMessage = findViewById(R.id.et_message);
        btnSend = findViewById(R.id.btn_send);
        btnDeleteChat = findViewById(R.id.btn_delete_chat);
        ivChatUserPic = findViewById(R.id.iv_chat_user_pic);
        lvMessages = findViewById(R.id.lv_messages);
        TextView tvChatUserName = findViewById(R.id.tv_chat_user_name);

        dbHelper = new DBHelper(this);

        // Get current user ID from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("CoworkingApp", MODE_PRIVATE);
        currentUserId = prefs.getInt("userId", -1);

        adapter = new MessageAdapter(this, messageList, currentUserId);
        lvMessages.setAdapter(adapter);

        // Get other user ID from intent
        otherUserId = getIntent().getIntExtra("otherUserId", -1);
        otherUserName = getIntent().getStringExtra("otherUserName");

        // Set title in header
        if (tvChatUserName != null && otherUserName != null) {
            tvChatUserName.setText(otherUserName);
        }

        // Load other user's profile picture
        loadOtherUserProfilePic();

        // Load messages
        loadMessages();

        // Send button click listener
        btnSend.setOnClickListener(v -> {
            String messageText = etMessage.getText().toString().trim();
            if (!messageText.isEmpty()) {
                // Save message on background thread
                new Thread(() -> {
                    long result = dbHelper.addMessage(currentUserId, otherUserId, messageText);
                    
                    runOnUiThread(() -> {
                        if (result > 0) {
                            etMessage.setText("");
                            loadMessages();
                        } else {
                            Toast.makeText(ChatActivity.this, "Erreur lors de l'envoi", Toast.LENGTH_SHORT).show();
                        }
                    });
                }).start();
            } else {
                Toast.makeText(ChatActivity.this, "Veuillez entrer un message", Toast.LENGTH_SHORT).show();
            }
        });

        // Delete chat button click listener
        btnDeleteChat.setOnClickListener(v -> showDeleteConfirmationDialog());
    }

    private void loadMessages() {
        if (currentUserId != -1 && otherUserId != -1) {
            // Load messages on background thread to avoid main thread issues
            new Thread(() -> {
                final List<Message> messages = dbHelper.getMessagesBetweenUsers(currentUserId, otherUserId);
                
                // Update UI on main thread
                runOnUiThread(() -> {
                    if (adapter == null) {
                        adapter = new MessageAdapter(ChatActivity.this, new ArrayList<>(), currentUserId);
                        lvMessages.setAdapter(adapter);
                    }
                    adapter.replaceMessages(messages);
                    
                    // Mark messages as read
                    dbHelper.markMessagesAsRead(currentUserId, otherUserId);
                    
                    // Scroll to bottom
                    if (!messages.isEmpty()) {
                        lvMessages.setSelection(messages.size() - 1);
                    }
                });
            }).start();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMessages();
        refreshHandler.postDelayed(refreshRunnable, 1000);
    }

    @Override
    protected void onPause() {
        super.onPause();
        refreshHandler.removeCallbacks(refreshRunnable);
    }

    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
            .setTitle("Supprimer la conversation")
            .setMessage("Êtes-vous sûr de vouloir supprimer cette conversation ?")
            .setPositiveButton("Oui", (dialog, which) -> deleteChat())
            .setNegativeButton("Non", (dialog, which) -> dialog.dismiss())
            .show();
    }

    private void deleteChat() {
        new Thread(() -> {
            // Delete all messages between these two users
            dbHelper.deleteMessagesBetweenUsers(currentUserId, otherUserId);
            
            runOnUiThread(() -> {
                Toast.makeText(ChatActivity.this, "Conversation supprimée", Toast.LENGTH_SHORT).show();
                // Go back to previous screen
                finish();
            });
        }).start();
    }

        private void loadOtherUserProfilePic() {
        try {
            if (ivChatUserPic == null || otherUserId == -1) {
                return;
            }

            new Thread(() -> {
                com.example.myapplication.model.User user = dbHelper.getUserById(otherUserId);
                runOnUiThread(() -> {
                    String url = user != null ? user.getProfilePicUrl() : "";
                    if (url != null && !url.isEmpty()) {
                        Glide.with(ChatActivity.this)
                                .load(url)
                                .placeholder(android.R.drawable.ic_menu_view)
                                .error(android.R.drawable.ic_menu_view)
                                .circleCrop()
                                .into(ivChatUserPic);
                    } else {
                        ivChatUserPic.setImageResource(android.R.drawable.ic_menu_view);
                    }
                });
            }).start();
        } catch (Exception e) {
            ivChatUserPic.setImageResource(android.R.drawable.ic_menu_view);
        }
    }
}





