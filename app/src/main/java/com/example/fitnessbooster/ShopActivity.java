package com.example.fitnessbooster;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

public class ShopActivity extends AppCompatActivity {

    private TextView tvUserGold;
    private Button btnBuyGoldName, btnBack;
    private FirebaseFirestore db;
    private String userId;
    private long currentGold = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shop);

        tvUserGold = findViewById(R.id.tvUserGold);
        btnBuyGoldName = findViewById(R.id.btnBuyGoldName);
        btnBack = findViewById(R.id.btnBack);

        db = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        loadGold();

        btnBuyGoldName.setOnClickListener(v -> buyItem("Golden Name", 5));
        btnBack.setOnClickListener(v -> finish());
    }

    private void loadGold() {
        db.collection("users").document(userId).get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                Long gold = doc.getLong("gold");
                if (gold == null) gold = 0L;
                currentGold = gold;
                tvUserGold.setText("💰 " + currentGold + " Gold");

                // Check if already bought
                String color = doc.getString("nameColor");
                if ("gold".equals(color)) {
                    btnBuyGoldName.setText("OWNED");
                    btnBuyGoldName.setEnabled(false);
                }
            }
        });
    }

    private void buyItem(String itemName, int cost) {
        if (currentGold >= cost) {
            // Deduct Gold and Unlock Item
            DocumentReference userRef = db.collection("users").document(userId);

            db.runTransaction(transaction -> {
                transaction.update(userRef, "gold", currentGold - cost);
                transaction.update(userRef, "nameColor", "gold"); // The Magic Tag
                return null;
            }).addOnSuccessListener(aVoid -> {
                Toast.makeText(this, "Purchase Successful!", Toast.LENGTH_SHORT).show();
                loadGold(); // Refresh UI
            }).addOnFailureListener(e -> {
                Toast.makeText(this, "Purchase Failed", Toast.LENGTH_SHORT).show();
            });
        } else {
            Toast.makeText(this, "Not enough Gold!", Toast.LENGTH_SHORT).show();
        }
    }
}