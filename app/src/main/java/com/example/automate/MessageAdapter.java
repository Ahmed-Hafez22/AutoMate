package com.example.automate;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class MessageAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    List<Message> messageList;

    public MessageAdapter(List<Message> messageList) {
        this.messageList = messageList;
    }

    // 1. Determine which layout to use (User, Bot, or Loading)
    @Override
    public int getItemViewType(int position) {
        Message message = messageList.get(position);
        if (message.getSentBy().equals(Message.SENT_BY_ME)) {
            return 0;
        } else if (message.getSentBy().equals(Message.SENT_BY_BOT)) {
            return 1;
        } else {
            return 2; // 2 = Loading Indicator
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == 0) {
            // User Message
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message_sent, parent, false);
            return new UserViewHolder(view);
        } else if (viewType == 1) {
            // Bot Message
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message_received, parent, false);
            return new BotViewHolder(view);
        } else {
            // Loading Message (Typing...)
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_loading, parent, false);
            return new LoadingViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        // If it's a loading view, we don't need to set text. Just let it animate.
        if (holder instanceof UserViewHolder) {
            Message message = messageList.get(position);
            ((UserViewHolder) holder).messageText.setText(message.getMessage());
            if (message.getTime() != null) ((UserViewHolder) holder).timeText.setText(message.getTime());

        } else if (holder instanceof BotViewHolder) {
            Message message = messageList.get(position);
            ((BotViewHolder) holder).messageText.setText(message.getMessage());
            if (message.getTime() != null) ((BotViewHolder) holder).timeText.setText(message.getTime());
        }
    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }

    // --- ViewHolders ---

    public class UserViewHolder extends RecyclerView.ViewHolder {
        TextView messageText, timeText;
        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            messageText = itemView.findViewById(R.id.textMessage);
            timeText = itemView.findViewById(R.id.textTime);
        }
    }

    public class BotViewHolder extends RecyclerView.ViewHolder {
        TextView messageText, timeText;
        public BotViewHolder(@NonNull View itemView) {
            super(itemView);
            messageText = itemView.findViewById(R.id.textMessage);
            timeText = itemView.findViewById(R.id.textTime);
        }
    }

    public class LoadingViewHolder extends RecyclerView.ViewHolder {
        // We don't need to change anything here, the XML does the work
        public LoadingViewHolder(@NonNull View itemView) {
            super(itemView);
        }
    }
}