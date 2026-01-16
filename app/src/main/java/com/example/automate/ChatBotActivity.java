package com.example.automate;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.graphics.Bitmap;
import android.provider.MediaStore;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.cardview.widget.CardView;
import android.widget.ImageView;
import android.app.AlertDialog;
import androidx.activity.result.contract.ActivityResultContracts;
import java.io.ByteArrayOutputStream;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import android.util.Base64;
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
    ImageButton sendBtn, backBtn, attachBtn, removeImageBtn;
    ImageView imageView;
    CardView imagePreviewContainer;
    List<Message> messageList;
    MessageAdapter messageAdapter;
    Bitmap selectedBitmap = null;

    // --- PASTE YOUR API KEY HERE ---
    String API_KEY = "AIzaSyAh6htIa7F55iYh6eiiHTg1jsQsehG_vkk";

    ActivityResultLauncher<PickVisualMediaRequest> pickMedia = registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
        if (uri != null) {
            try {
                selectedBitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);

                imageView.setImageBitmap(selectedBitmap);
                imagePreviewContainer.setVisibility(View.VISIBLE);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    });

    ActivityResultLauncher<Void> takePictureLauncher = registerForActivityResult(
            new ActivityResultContracts.TakePicturePreview(), bitmap -> {
                if (bitmap != null) {
                    selectedBitmap = bitmap;
                    imageView.setImageBitmap(selectedBitmap);
                    imagePreviewContainer.setVisibility(View.VISIBLE);
                }
            });

    private String encodeImageToBase64(Bitmap bitmap) {
        // 1. Resize giant images to max 1024 pixels (Prevents app freeze)
        int limit = 1024;
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();

        if (width > limit || height > limit) {
            float ratio = (float) width / height;
            if (width > height) {
                width = limit;
                height = (int) (width / ratio);
            } else {
                height = limit;
                width = (int) (height * ratio);
            }
            bitmap = Bitmap.createScaledBitmap(bitmap, width, height, true);
        }

        // 2. Compress to JPEG
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos);
        byte[] imageBytes = baos.toByteArray();

        // 3. Convert to String
        return Base64.encodeToString(imageBytes, Base64.NO_WRAP);
    }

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
        attachBtn = findViewById(R.id.attachBtn);
        imagePreviewContainer = findViewById(R.id.imagePreviewContainer);
        imageView = findViewById(R.id.imagePreview);
        removeImageBtn = findViewById(R.id.removeImageBtn);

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

            if (!question.isEmpty() || selectedBitmap != null) {

                addToChat(question, Message.SENT_BY_ME, selectedBitmap);

                callGeminiAPI(question, selectedBitmap);

                messageInput.setText("");
                imagePreviewContainer.setVisibility(View.GONE);
            }
        });

        attachBtn.setOnClickListener(v -> {
            String[] options = {"Camera", "Gallery"};

            new AlertDialog.Builder(this)
                    .setTitle("Select Image")
                    .setItems(options, (dialog, which) -> {
                        if (which == 0) {
                            takePictureLauncher.launch(null);
                        } else {
                            pickMedia.launch(new PickVisualMediaRequest.Builder()
                                    .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                                    .build());
                        }
                    })
                    .show();
        });

        removeImageBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectedBitmap = null;
                imagePreviewContainer.setVisibility(View.GONE);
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
    void addToChat(String message, String sentBy, Bitmap image) {
        runOnUiThread(() -> {
            // 1. Get current time (e.g., "10:30 PM")
            SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
            String currentTime = sdf.format(new Date());

            // 2. Create message with the time
            messageList.add(new Message(message, sentBy, currentTime, image));

            messageAdapter.notifyDataSetChanged();
            recyclerView.smoothScrollToPosition(messageAdapter.getItemCount());
        });
    }
        void addToChat(String message, String sentBy) {
            addToChat(message, sentBy, null);
        }

    // 5. The Brain: Talking to Gemini API
    void callGeminiAPI(String question, Bitmap image) {
        // 1. ADD LOADING BUBBLE
        messageList.add(new Message("...", Message.SENT_BY_LOADING, null, null));
        messageAdapter.notifyItemInserted(messageList.size() - 1);
        recyclerView.smoothScrollToPosition(messageList.size() - 1);

        // 2. PREPARE THE JSON BODY
        JSONObject jsonBody = new JSONObject();
        try {
            JSONArray partsArray = new JSONArray();

            // A. If there is text, add the text part
            if (question != null && !question.trim().isEmpty()) {
                JSONObject textPart = new JSONObject();
                textPart.put("text", question);
                partsArray.put(textPart);
            }

            // B. If there is an image, add the image part (Base64)
            if (image != null) {
                JSONObject imagePart = new JSONObject();
                JSONObject inlineData = new JSONObject();
                inlineData.put("mime_type", "image/jpeg");
                inlineData.put("data", encodeImageToBase64(image)); // Uses your helper method
                imagePart.put("inline_data", inlineData);
                partsArray.put(imagePart);
            }

            // Combine parts into "contents"
            JSONObject contentPart = new JSONObject();
            contentPart.put("parts", partsArray);

            JSONArray contentsArray = new JSONArray();
            contentsArray.put(contentPart);

            jsonBody.put("contents", contentsArray);

        } catch (JSONException e) {
            e.printStackTrace();
        }

        // 3. SEND THE REQUEST
        RequestBody body = RequestBody.create(jsonBody.toString(), JSON);
        String safeKey = API_KEY.trim();

        Request request = new Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + safeKey)
                .post(body)
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                // FAILURE: Remove loading and show error
                runOnUiThread(() -> {
                    removeLoadingBubble();
                    addToChat("Connection Error: " + e.getMessage(), Message.SENT_BY_BOT);
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                // SUCCESS: Remove loading first
                runOnUiThread(() -> {
                    removeLoadingBubble();
                });

                if (response.isSuccessful()) {
                    try {
                        String responseBody = response.body().string();
                        JSONObject jsonResponse = new JSONObject(responseBody);

                        // Parse the answer
                        JSONArray candidates = jsonResponse.getJSONArray("candidates");
                        JSONObject content = candidates.getJSONObject(0).getJSONObject("content");
                        JSONArray parts = content.getJSONArray("parts");
                        String result = parts.getJSONObject(0).getString("text");

                        // Show the answer
                        addToChat(result, Message.SENT_BY_BOT);

                    } catch (JSONException e) {
                        e.printStackTrace();
                        addToChat("Parsing Error: Could not understand AI response.", Message.SENT_BY_BOT);
                    }
                } else {
                    // API Error (e.g., Quota exceeded or Bad Request)
                    String errorBody = response.body().string();
                    addToChat("Server Error: " + response.code() + "\n" + errorBody, Message.SENT_BY_BOT);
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