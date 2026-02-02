package com.example.fitnessbooster;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class LeaderboardActivity extends AppCompatActivity {

    private LinearLayout container;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_leaderboard);

        container = findViewById(R.id.leaderboardContainer);
        db = FirebaseFirestore.getInstance();

        loadTopPlayers();
    }

    private void loadTopPlayers() {
        // Query: Get Users, Order by XP (High to Low), Limit to Top 10
        db.collection("users")
                .orderBy("xp", Query.Direction.DESCENDING)
                .limit(10)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    int rank = 1;
                    container.removeAllViews(); // Clear list before loading

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Long xp = document.getLong("xp");
                        if (xp == null) xp = 0L;

                        String name = document.getString("name");
                        if (name == null || name.isEmpty()) {
                            name = "Athlete " + document.getId().substring(0, 4);
                        }

                        // Inflate the row layout
                        View rowView = LayoutInflater.from(this).inflate(R.layout.item_leaderboard, container, false);

                        TextView tvRank = rowView.findViewById(R.id.tvRank);
                        TextView tvName = rowView.findViewById(R.id.tvName);
                        TextView tvScore = rowView.findViewById(R.id.tvScore);

                        tvRank.setText("#" + rank);
                        tvName.setText(name);
                        tvScore.setText(xp + " XP");

                        // --- NEW: CHECK GOLD NAME FOR THIS PLAYER ---
                        String nameColor = document.getString("nameColor");
                        if ("gold".equals(nameColor)) {
                            tvName.setTextColor(Color.parseColor("#FFD700")); // Shiny Gold
                        } else {
                            tvName.setTextColor(Color.parseColor("#212121")); // Normal Black
                        }

                        container.addView(rowView);
                        rank++;
                    }
                });
    }
}