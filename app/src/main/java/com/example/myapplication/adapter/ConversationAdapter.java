package com.example.myapplication.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.bumptech.glide.Glide;
import com.example.myapplication.ChatActivity;
import com.example.myapplication.R;
import com.example.myapplication.model.Conversation;

import java.util.List;

public class ConversationAdapter extends ArrayAdapter<Conversation> {

    private Context context;
    private List<Conversation> conversations;

    public ConversationAdapter(Context context, List<Conversation> conversations) {
        super(context, 0, conversations);
        this.context = context;
        this.conversations = conversations;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_conversation, parent, false);
        }

        final Conversation conversation = conversations.get(position);

        ImageView ivAvatar = convertView.findViewById(R.id.iv_conversation_avatar);
        TextView tvUserName = convertView.findViewById(R.id.tv_conversation_user_name);
        TextView tvLastMessage = convertView.findViewById(R.id.tv_conversation_last_message);
        TextView tvTimestamp = convertView.findViewById(R.id.tv_conversation_timestamp);
        TextView tvUnreadCount = convertView.findViewById(R.id.tv_unread_count);

        if (tvUserName != null) tvUserName.setText(conversation.getUserName());
        if (tvLastMessage != null) tvLastMessage.setText(conversation.getLastMessage());
        if (tvTimestamp != null) tvTimestamp.setText(conversation.getLastTimestampFormatted());

        // Load user profile picture
        if (ivAvatar != null) {
            loadProfilePicture(ivAvatar, conversation);
        }

        if (tvUnreadCount != null) {
            if (conversation.getUnreadCount() > 0) {
                tvUnreadCount.setVisibility(View.VISIBLE);
                tvUnreadCount.setText(String.valueOf(conversation.getUnreadCount()));
            } else {
                tvUnreadCount.setVisibility(View.GONE);
            }
        }

        // Click listener to open chat
        convertView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ChatActivity.class);
            intent.putExtra("otherUserId", conversation.getUserId());
            intent.putExtra("otherUserName", conversation.getUserName());
            context.startActivity(intent);
        });

        return convertView;
    }

    public void replaceConversations(List<Conversation> newConversations) {
        conversations.clear();
        if (newConversations != null) {
            conversations.addAll(newConversations);
        }
        notifyDataSetChanged();
    }

        private void loadProfilePicture(ImageView imageView, Conversation conversation) {
        try {
            String url = conversation.getProfilePicUrl();
            if (url != null && !url.isEmpty()) {
                Glide.with(context)
                        .load(url)
                        .placeholder(android.R.drawable.ic_menu_view)
                        .error(android.R.drawable.ic_menu_view)
                        .circleCrop()
                        .into(imageView);
            } else {
                imageView.setImageResource(android.R.drawable.ic_menu_view);
            }
        } catch (Exception e) {
            imageView.setImageResource(android.R.drawable.ic_menu_view);
        }
    }
}




