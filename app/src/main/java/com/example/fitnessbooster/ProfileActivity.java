package com.example.fitnessbooster;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvLevel, tvXpStats, tvName;
    private ProgressBar levelProgress;
    private CardView badge1, badge2;
    private Button btnEditName, btnShare; // Added btnShare
    private FirebaseFirestore db;
    private String uid;

    // Stats to share
    private String myName = "Athlete";
    private long myLevel = 1;
    private long myXP = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        tvLevel = findViewById(R.id.tvLevel);
        tvXpStats = findViewById(R.id.tvXpStats);
        tvName = findViewById(R.id.tvName);
        levelProgress = findViewById(R.id.levelProgress);
        badge1 = findViewById(R.id.badge1);
        badge2 = findViewById(R.id.badge2);
        btnEditName = findViewById(R.id.btnEditName);
        btnShare = findViewById(R.id.btnShare); // Bind it

        db = FirebaseFirestore.getInstance();
        uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        loadProfile();

        btnEditName.setOnClickListener(v -> showNameDialog());

        // --- SHARE LOGIC ---
        btnShare.setOnClickListener(v -> shareStats());
    }

    private void shareStats() {
        String shareBody = "🚀 I am crushing it on FitnessBooster! \n" +
                "👤 Name: " + myName + "\n" +
                "⭐ Level: " + myLevel + "\n" +
                "⚡ Total XP: " + myXP + "\n" +
                "Can you beat my score?";

        Intent sharingIntent = new Intent(Intent.ACTION_SEND);
        sharingIntent.setType("text/plain");
        sharingIntent.putExtra(Intent.EXTRA_SUBJECT, "My Fitness Stats");
        sharingIntent.putExtra(Intent.EXTRA_TEXT, shareBody);
        startActivity(Intent.createChooser(sharingIntent, "Share via"));
    }

    private void showNameDialog() {
        final EditText input = new EditText(this);
        input.setHint("Enter your name");

        new AlertDialog.Builder(this)
                .setTitle("Update Profile")
                .setMessage("What should we call you?")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newName = input.getText().toString();
                    if (!newName.isEmpty()) {
                        saveName(newName);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void saveName(String name) {
        db.collection("users").document(uid).update("name", name)
                .addOnSuccessListener(aVoid -> {
                    tvName.setText(name);
                    Toast.makeText(this, "Name Updated!", Toast.LENGTH_SHORT).show();
                    loadProfile(); // Refresh to update share variable
                });
    }

    private void loadProfile() {
        db.collection("users").document(uid).get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                Long xp = documentSnapshot.getLong("xp");
                if (xp == null) xp = 0L;

                String name = documentSnapshot.getString("name");
                if (name == null || name.isEmpty()) name = "Athlete";

                // Store for sharing
                myName = name;
                myXP = xp;
                myLevel = (xp / 100) + 1;

                tvName.setText(name);

                String nameColor = documentSnapshot.getString("nameColor");
                if ("gold".equals(nameColor)) {
                    tvName.setTextColor(Color.parseColor("#FFD700"));
                } else {
                    tvName.setTextColor(Color.WHITE);
                }

                long level = (xp / 100) + 1;
                long progress = xp % 100;

                tvLevel.setText("LEVEL " + level);
                tvXpStats.setText(progress + " / 100 XP");
                levelProgress.setProgress((int) progress);

                if (xp >= 100) {
                    badge1.setCardBackgroundColor(Color.parseColor("#FFD700"));
                    ((TextView)badge1.getChildAt(0)).setText("ROOKIE\nUNLOCKED");
                    ((TextView)badge1.getChildAt(0)).setTextColor(Color.BLACK);
                }
                if (xp >= 500) {
                    badge2.setCardBackgroundColor(Color.parseColor("#00E5FF"));
                    ((TextView)badge2.getChildAt(0)).setText("PRO\nUNLOCKED");
                    ((TextView)badge2.getChildAt(0)).setTextColor(Color.BLACK);
                }
            }
        });
    }
}