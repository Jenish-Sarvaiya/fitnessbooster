package com.example.fitnessbooster;

import android.animation.ObjectAnimator;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.animation.BounceInterpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class DashboardActivity extends AppCompatActivity {

    private TextView tvXP, tvStreak, tvName, tvGold;
    private Button btnQuest1, btnQuest2, btnQuest3;
    private FloatingActionButton btnProfile, btnLeaderboard, btnProgress;
    private FirebaseFirestore db;
    private String userId;
    private long currentLevel = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Bind UI
        tvXP = findViewById(R.id.tvXP);
        tvStreak = findViewById(R.id.tvStreak);
        tvName = findViewById(R.id.tvName);
        tvGold = findViewById(R.id.tvGold);
        btnQuest1 = findViewById(R.id.btnQuest1);
        btnQuest2 = findViewById(R.id.btnQuest2);
        btnQuest3 = findViewById(R.id.btnQuest3);

        btnProfile = findViewById(R.id.btnProfile);
        btnLeaderboard = findViewById(R.id.btnLeaderboard);
        btnProgress = findViewById(R.id.btnProgress);

        db = FirebaseFirestore.getInstance();
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        }

        // Quests
        btnQuest1.setOnClickListener(v -> completeQuest(1, 50, 1));
        btnQuest2.setOnClickListener(v -> completeQuest(2, 100, 2));
        btnQuest3.setOnClickListener(v -> completeQuest(3, 200, 5));

        // --- ANIMATED NAVIGATION START ---
        btnProfile.setOnClickListener(v -> {
            startActivity(new Intent(this, ProfileActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        btnLeaderboard.setOnClickListener(v -> {
            startActivity(new Intent(this, LeaderboardActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        btnProgress.setOnClickListener(v -> {
            startActivity(new Intent(this, ProgressActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

        tvGold.setOnClickListener(v -> {
            startActivity(new Intent(this, ShopActivity.class));
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
        // --- ANIMATED NAVIGATION END ---
    }

    @Override
    protected void onResume() {
        super.onResume();
        if(userId != null) loadUserData();
    }

    private void loadUserData() {
        DocumentReference userRef = db.collection("users").document(userId);
        userRef.get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                Long xp = doc.getLong("xp");
                if (xp == null) xp = 0L;

                // Level Up Logic
                long calculatedLevel = (xp / 100) + 1;
                if (currentLevel != -1 && calculatedLevel > currentLevel) {
                    showLevelUpDialog(calculatedLevel);
                }
                currentLevel = calculatedLevel;

                tvXP.setText(xp + " XP");
                tvStreak.setText("🔥 " + doc.getLong("streak") + " Days");

                Long gold = doc.getLong("gold");
                if (gold == null) gold = 0L;
                tvGold.setText("💰 " + gold + " Gold");

                String name = doc.getString("name");
                tvName.setText(name != null ? name : "Athlete");

                String nameColor = doc.getString("nameColor");
                if ("gold".equals(nameColor)) {
                    tvName.setTextColor(Color.parseColor("#FFD700"));
                } else {
                    tvName.setTextColor(Color.parseColor("#212121"));
                }

                String today = getTodayDate();
                String lastDate = doc.getString("lastActiveDate");

                if (!today.equals(lastDate)) {
                    resetDailyQuests(userRef, today);
                } else {
                    updateButtonState(btnQuest1, doc.getBoolean("q1_done"));
                    updateButtonState(btnQuest2, doc.getBoolean("q2_done"));
                    updateButtonState(btnQuest3, doc.getBoolean("q3_done"));
                }
            } else {
                Map<String, Object> user = new HashMap<>();
                user.put("xp", 0);
                user.put("gold", 0);
                user.put("streak", 0);
                user.put("name", "Athlete");
                userRef.set(user);
            }
        });
    }

    private void showLevelUpDialog(long newLevel) {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_level_up);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));

        TextView tvNewLevel = dialog.findViewById(R.id.tvNewLevel);
        tvNewLevel.setText("You are now Level " + newLevel);

        ImageView imgTrophy = dialog.findViewById(R.id.imgTrophy);
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(imgTrophy, "scaleX", 0.0f, 1.0f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(imgTrophy, "scaleY", 0.0f, 1.0f);
        scaleX.setDuration(500);
        scaleY.setDuration(500);
        scaleX.setInterpolator(new BounceInterpolator());
        scaleY.setInterpolator(new BounceInterpolator());
        scaleX.start();
        scaleY.start();

        Button btnAwesome = dialog.findViewById(R.id.btnAwesome);
        btnAwesome.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void completeQuest(int questId, int xpReward, int goldReward) {
        DocumentReference userRef = db.collection("users").document(userId);

        db.runTransaction(transaction -> {
            Long currentXp = transaction.get(userRef).getLong("xp");
            Long currentGold = transaction.get(userRef).getLong("gold");
            Long currentStreak = transaction.get(userRef).getLong("streak");
            String lastDate = transaction.get(userRef).getString("lastActiveDate");
            String today = getTodayDate();

            long newXp = (currentXp == null ? 0 : currentXp) + xpReward;
            long newGold = (currentGold == null ? 0 : currentGold) + goldReward;

            long newStreak = (currentStreak == null ? 0 : currentStreak);
            if (lastDate != null && !lastDate.equals(today)) {
                newStreak++;
            }

            transaction.update(userRef, "xp", newXp);
            transaction.update(userRef, "gold", newGold);
            transaction.update(userRef, "streak", newStreak);
            transaction.update(userRef, "lastActiveDate", today);
            transaction.update(userRef, "q" + questId + "_done", true);

            return null;
        }).addOnSuccessListener(results -> {
            Toast.makeText(this, "Quest Complete! +" + goldReward + " Gold", Toast.LENGTH_SHORT).show();
            loadUserData();
        });
    }

    private void resetDailyQuests(DocumentReference userRef, String today) {
        userRef.update("lastActiveDate", today, "q1_done", false, "q2_done", false, "q3_done", false)
                .addOnSuccessListener(aVoid -> loadUserData());
    }

    private void updateButtonState(Button btn, Boolean isDone) {
        if (isDone != null && isDone) {
            btn.setEnabled(false);
            btn.setText("Done");
            btn.setAlpha(0.5f);
        } else {
            btn.setEnabled(true);
            btn.setText("Claim");
            btn.setAlpha(1.0f);
        }
    }

    private String getTodayDate() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }
}