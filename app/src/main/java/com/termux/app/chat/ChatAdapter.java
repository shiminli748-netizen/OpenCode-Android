package com.termux.app.chat;

import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.termux.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import io.noties.markwon.Markwon;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder> {

    private final List<ChatMessage> messages;
    private final Markwon markwon;

    public ChatAdapter(List<ChatMessage> messages, Markwon markwon) {
        this.messages = messages;
        this.markwon = markwon;
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_chat_message, parent, false);
        return new ChatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        ChatMessage message = messages.get(position);
        boolean isUser = message.isUser();

        // Set sender name
        holder.sender.setText(isUser ? "You" : "OpenCode AI");

        // Set message content - use Markwon for assistant messages
        if (isUser) {
            holder.content.setText(message.getContent());
        } else {
            markwon.setMarkdown(holder.content, message.getContent());
        }

        // Set timestamp
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
        holder.timestamp.setText(sdf.format(new Date(message.getTimestamp())));

        // Apply different alignment and background for user vs AI messages
        LinearLayout container = (LinearLayout) holder.itemView;

        if (isUser) {
            // User messages: aligned right, blue background
            container.setHorizontalGravity(Gravity.END);
            container.setGravity(Gravity.END);

            holder.sender.setGravity(Gravity.END);
            holder.content.setGravity(Gravity.END);
            holder.timestamp.setGravity(Gravity.END);

            GradientDrawable userBg = new GradientDrawable();
            userBg.setColor(0xFF2D5F8A);
            userBg.setCornerRadius(16f);
            holder.content.setBackground(userBg);
        } else {
            // AI messages: aligned left, dark background
            container.setHorizontalGravity(Gravity.START);
            container.setGravity(Gravity.START);

            holder.sender.setGravity(Gravity.START);
            holder.content.setGravity(Gravity.START);
            holder.timestamp.setGravity(Gravity.START);

            GradientDrawable aiBg = new GradientDrawable();
            aiBg.setColor(0xFF333333);
            aiBg.setCornerRadius(16f);
            holder.content.setBackground(aiBg);
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    static class ChatViewHolder extends RecyclerView.ViewHolder {
        TextView sender;
        TextView content;
        TextView timestamp;

        ChatViewHolder(@NonNull View itemView) {
            super(itemView);
            sender = itemView.findViewById(R.id.message_sender);
            content = itemView.findViewById(R.id.message_content);
            timestamp = itemView.findViewById(R.id.message_timestamp);
        }
    }
}
