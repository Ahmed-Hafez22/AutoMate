package com.example.automate;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class ChatBotActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    EditText messageInput;
    ImageButton sendBtn, backBtn;
    ProgressBar progressBar;

    List<Message> messageList;
    MessageAdapter messageAdapter;

    // --- PASTE YOUR API KEY HERE ---
    String API_KEY = "AIzaSyAh6htIa7F55iYh6eiiHTg1jsQsehG_vkk";

    // OkHttp Client (The Browser)
    public static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS) // Time to find the server
            .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)    // Time to wait for the answer
            .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)   // Time to send your message
            .build();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        View decorView = getWindow().getDecorView();
        int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY; // "Sticky" keeps them hidden even if you tap
        decorView.setSystemUiVisibility(uiOptions);

        setContentView(R.layout.activity_chat_bot);

        // 1. Setup UI
        messageInput = findViewById(R.id.messageInput);
        sendBtn = findViewById(R.id.sendBtn);
        backBtn = findViewById(R.id.backBtn);
        recyclerView = findViewById(R.id.chatRecyclerView);

        // 2. Setup List & Adapter
        messageList = new ArrayList<>();
        messageAdapter = new MessageAdapter(messageList);
        recyclerView.setAdapter(messageAdapter);
        LinearLayoutManager llm = new LinearLayoutManager(this);
        llm.setStackFromEnd(true); // Auto-scroll to bottom
        recyclerView.setLayoutManager(llm);

        // 3. Add a "Welcome" message from the bot
        addToChat("Hello! I am AutoMate. How can I help you with your car today?", Message.SENT_BY_BOT);

        // 4. Send Button Click
        sendBtn.setOnClickListener(v -> {
            String question = messageInput.getText().toString().trim();
            if(!question.isEmpty()){
                addToChat(question, Message.SENT_BY_ME);
                messageInput.setText(""); // Clear input
                callGeminiAPI(question); // Ask the AI
            }
        });

        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent returnToUserPage = new Intent(ChatBotActivity.this, user.class);
                startActivity(returnToUserPage);
                finish();
            }
        });
    }

    // Helper to add message to screen
    // Helper to add message to screen with Real Time
    void addToChat(String message, String sentBy) {
        runOnUiThread(() -> {
            // 1. Get current time (e.g., "10:30 PM")
            SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
            String currentTime = sdf.format(new Date());

            // 2. Create message with the time
            messageList.add(new Message(message, sentBy, currentTime));

            messageAdapter.notifyDataSetChanged();
            recyclerView.smoothScrollToPosition(messageAdapter.getItemCount());
        });
    }

    // 5. The Brain: Talking to Gemini API
    void callGeminiAPI(String question) {
        // 1. ADD LOADING BUBBLE
        // We add a fake message with type "loading"
        messageList.add(new Message("...", Message.SENT_BY_LOADING, null));
        messageAdapter.notifyItemInserted(messageList.size() - 1);
        recyclerView.smoothScrollToPosition(messageList.size() - 1);

        // Prepare the JSON body
        JSONObject jsonBody = new JSONObject();
        try {
            JSONObject textPart = new JSONObject();
            textPart.put("text", question);
            JSONArray partsArray = new JSONArray();
            partsArray.put(textPart);
            JSONObject contentPart = new JSONObject();
            contentPart.put("parts", partsArray);
            JSONArray contentsArray = new JSONArray();
            contentsArray.put(contentPart);
            jsonBody.put("contents", contentsArray);
        } catch (JSONException e) {
            e.printStackTrace();
        }

        RequestBody body = RequestBody.create(jsonBody.toString(), JSON);
        String safeKey = API_KEY.trim();

        Request request = new Request.Builder().url("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + safeKey).post(body).build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                // 2. REMOVE LOADING & SHOW ERROR
                runOnUiThread(() -> {
                    removeLoadingBubble(); // Helper function (see below)
                    addToChat("Connection Error: " + e.getMessage(), Message.SENT_BY_BOT);
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                // 3. REMOVE LOADING ON SUCCESS
                runOnUiThread(() -> {
                    removeLoadingBubble(); // Helper function
                });

                if (response.isSuccessful()) {
                    try {
                        String responseBody = response.body().string();
                        JSONObject jsonResponse = new JSONObject(responseBody);
                        JSONArray candidates = jsonResponse.getJSONArray("candidates");
                        JSONObject content = candidates.getJSONObject(0).getJSONObject("content");
                        JSONArray parts = content.getJSONArray("parts");
                        String result = parts.getJSONObject(0).getString("text");

                        addToChat(result, Message.SENT_BY_BOT);

                    } catch (JSONException e) {
                        e.printStackTrace();
                        addToChat("Parsing Error.", Message.SENT_BY_BOT);
                    }
                } else {
                    String errorBody = response.body().string();
                    addToChat("Server Error: " + response.code(), Message.SENT_BY_BOT);
                }
            }
        });
    }

    // --- ADD THIS HELPER FUNCTION AT THE BOTTOM OF THE CLASS ---
    void removeLoadingBubble() {
        if (messageList.size() > 0) {
            // Check if the last message is a loading bubble
            int lastIndex = messageList.size() - 1;
            if (messageList.get(lastIndex).getSentBy().equals(Message.SENT_BY_LOADING)) {
                messageList.remove(lastIndex);
                messageAdapter.notifyItemRemoved(lastIndex);
            }
        }
    }
}