package com.example.automate;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class MessageAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    List<Message> messageList;

    public MessageAdapter(List<Message> messageList) {
        this.messageList = messageList;
    }

    @Override
    public int getItemViewType(int position) {
        Message message = messageList.get(position);
        if (message.getSentBy().equals(Message.SENT_BY_ME)) {
            return 0;
        } else if (message.getSentBy().equals(Message.SENT_BY_BOT)) {
            return 1;
        } else {
            return 2;
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == 0) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message_sent, parent, false);
            return new UserViewHolder(view);
        } else if (viewType == 1) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message_received, parent, false);
            return new BotViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_loading, parent, false);
            return new LoadingViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Message message = messageList.get(position);

        // --- USER MESSAGE LOGIC ---
        if (holder instanceof UserViewHolder) {
            UserViewHolder userHolder = (UserViewHolder) holder;

            userHolder.messageText.setText(message.getMessage());
            if (message.getTime() != null) userHolder.timeText.setText(message.getTime());

            // SAFETY CHECK: Only try to set image if the view exists
            if (userHolder.messageImage != null) {
                if (message.getImage() != null) {
                    userHolder.messageImage.setVisibility(View.VISIBLE);
                    userHolder.messageImage.setImageBitmap(message.getImage());
                } else {
                    userHolder.messageImage.setVisibility(View.GONE);
                }
            }
        }
        // --- BOT MESSAGE LOGIC ---
        else if (holder instanceof BotViewHolder) {
            BotViewHolder botHolder = (BotViewHolder) holder;
            botHolder.messageText.setText(message.getMessage());
            if (message.getTime() != null) botHolder.timeText.setText(message.getTime());
        }
    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }

    // --- VIEW HOLDERS ---

    public class UserViewHolder extends RecyclerView.ViewHolder {
        TextView messageText, timeText;
        ImageView messageImage; // The variable

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            messageText = itemView.findViewById(R.id.textMessage);
            timeText = itemView.findViewById(R.id.textTime);
            // CRITICAL: Ensure this ID matches your XML exactly
            messageImage = itemView.findViewById(R.id.imageMessage);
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
        public LoadingViewHolder(@NonNull View itemView) {
            super(itemView);
        }
    }
}