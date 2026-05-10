package com.example.myapplication.adapter;

import android.content.Context;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.example.myapplication.R;
import com.example.myapplication.model.Message;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MessageAdapter extends ArrayAdapter<Message> {

    private Context context;
    private List<Message> messages;
    private int currentUserId;

    public MessageAdapter(Context context, List<Message> messages, int currentUserId) {
        super(context, 0, messages);
        this.context = context;
        this.messages = messages;
        this.currentUserId = currentUserId;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        Message message = messages.get(position);
        
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_message, parent, false);
        }

        TextView tvMessageContent = convertView.findViewById(R.id.tv_message_content);
        TextView tvMessageTime = convertView.findViewById(R.id.tv_message_time);
        ViewGroup messageBubble = convertView.findViewById(R.id.message_bubble);

        boolean isSent = message.getSenderId() == currentUserId;

        // Set message content
        if (tvMessageContent != null) {
            tvMessageContent.setText(message.getContent());
            if (isSent) {
                tvMessageContent.setTextColor(context.getResources().getColor(android.R.color.black));
            } else {
                tvMessageContent.setTextColor(context.getResources().getColor(android.R.color.white));
            }
        }

        // Set message time
        if (tvMessageTime != null) {
            String time = formatTime(message.getTimestamp());
            tvMessageTime.setText(time);
            if (isSent) {
                tvMessageTime.setTextColor(context.getResources().getColor(android.R.color.darker_gray));
            } else {
                tvMessageTime.setTextColor(context.getResources().getColor(android.R.color.darker_gray));
            }
        }

        // Style message bubble based on sender
        if (messageBubble != null) {
            FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) messageBubble.getLayoutParams();
            if (params == null) {
                params = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT);
            }

            if (isSent) {
                // Sent message - align right with yellow background
                params.gravity = Gravity.END;
                messageBubble.setLayoutParams(params);
                messageBubble.setBackgroundResource(R.drawable.message_bubble_sent);
            } else {
                // Received message - align left with dark background
                params.gravity = Gravity.START;
                messageBubble.setLayoutParams(params);
                messageBubble.setBackgroundResource(R.drawable.message_bubble_received);
            }
        }

        return convertView;
    }

    public void replaceMessages(List<Message> newMessages) {
        messages.clear();
        if (newMessages != null) {
            messages.addAll(newMessages);
        }
        notifyDataSetChanged();
    }

    private String formatTime(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
        return sdf.format(new Date(timestamp));
    }
}

