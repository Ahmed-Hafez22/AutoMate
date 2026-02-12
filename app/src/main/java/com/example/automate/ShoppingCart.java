package com.example.automate;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class ShoppingCart extends AppCompatActivity {

    private RecyclerView recyclerView;
    private CartAdapter adapter;
    private List<CartItem> cartList;
    private TextView txtSubtotal, txtDelivery, txtDiscount, txtTotal;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    private static final double DELIVERY_FEE = 60.0;
    private static final double DISCOUNT_RATE = 0.10;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_shopping_cart);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        initViews();
        loadCartItems();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.cartRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        cartList = new ArrayList<>();
        adapter = new CartAdapter(this, cartList, this::updateItemQuantity);
        recyclerView.setAdapter(adapter);

        txtSubtotal = findViewById(R.id.txtSubtotal);
        txtDelivery = findViewById(R.id.txtDelivery);
        txtDiscount = findViewById(R.id.txtDiscount);
        txtTotal = findViewById(R.id.txtTotal);

        findViewById(R.id.backBtn).setOnClickListener(v -> finish());

        findViewById(R.id.btnCheckout).setOnClickListener(v -> {
            if (cartList.isEmpty()) {
                Toast.makeText(this, "Your cart is empty", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Proceeding to Checkout...", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadCartItems() {
        if (mAuth.getCurrentUser() == null) return;
        String uid = mAuth.getCurrentUser().getUid();

        db.collection("users").document(uid)
                .collection("cart").get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    cartList.clear();
                    if (!queryDocumentSnapshots.isEmpty()) {
                        for (DocumentSnapshot doc : queryDocumentSnapshots) {
                            CartItem item = doc.toObject(CartItem.class);
                            if (item != null) {
                                item.setDocumentId(doc.getId());
                                cartList.add((item));
                            }
                        }
                    }
                    adapter.notifyDataSetChanged();
                    calculateTotals();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load cart", Toast.LENGTH_SHORT).show();
                });

    }

    private void updateItemQuantity(CartItem item, int newQuantity) {
        if (mAuth.getCurrentUser() == null) return;
        String uid = mAuth.getCurrentUser().getUid();

        if (newQuantity == 0) {
            db.collection("users").document(uid).collection("cart")
                    .document(item.getDocumentId())
                    .delete()
                    .addOnSuccessListener(aVoid -> {
                        cartList.remove(item);
                        adapter.notifyDataSetChanged();
                        calculateTotals();
                    });
        } else {
            db.collection("users").document(uid).collection("cart")
                    .document(item.getDocumentId())
                    .update("quantity", newQuantity)
                    .addOnSuccessListener(aVoid -> {
                        item.setQuantity(newQuantity);
                        adapter.notifyDataSetChanged();
                        calculateTotals();
                    });
        }
    }

    private void calculateTotals() {
        double subTotal = 0;

        for (CartItem item : cartList) {
            subTotal += (item.getPrice() * item.getQuantity());
        }

        double discount = subTotal * DISCOUNT_RATE;
        double total = subTotal + DELIVERY_FEE - discount;

        txtSubtotal.setText((int)subTotal + " EPG");
        txtDelivery.setText((int)DELIVERY_FEE + " EPG");
        txtDiscount.setText("10%");
        txtTotal.setText((int)total + " EPG");
    }
}