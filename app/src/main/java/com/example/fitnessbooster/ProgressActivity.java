package com.example.fitnessbooster;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import java.util.ArrayList;

public class ProgressActivity extends AppCompatActivity {

    private BarChart barChart;
    private Button btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_progress);

        barChart = findViewById(R.id.barChart);
        btnBack = findViewById(R.id.btnBack);

        setupChart();
        loadDemoData();

        btnBack.setOnClickListener(v -> finish());
    }

    private void setupChart() {
        barChart.getDescription().setEnabled(false);
        barChart.setDrawGridBackground(false);
        barChart.getAxisRight().setEnabled(false);
        barChart.getAxisLeft().setDrawGridLines(false);
        barChart.getXAxis().setDrawGridLines(false);
        barChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        barChart.animateY(1500);
    }

    private void loadDemoData() {
        // 1. Get the User ID
        String uid = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser().getUid();

        // 2. Fetch REAL XP from Firestore
        com.google.firebase.firestore.FirebaseFirestore.getInstance()
                .collection("users").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {

                    long realXP = 0;
                    if (documentSnapshot.exists()) {
                        Long xp = documentSnapshot.getLong("xp");
                        if (xp != null) realXP = xp;
                    }

                    // 3. Create the Data List (Past days are FAKE, Today is REAL)
                    ArrayList<BarEntry> entries = new ArrayList<>();
                    entries.add(new BarEntry(0, 50));  // Mon (Fake History)
                    entries.add(new BarEntry(1, 120)); // Tue (Fake History)
                    entries.add(new BarEntry(2, 80));  // Wed (Fake History)
                    entries.add(new BarEntry(3, 150)); // Thu (Fake History)

                    // --- REAL DATA HERE ---
                    // We only show "Today's" progress as real
                    entries.add(new BarEntry(4, realXP)); // Fri (TODAY - REAL!)

                    entries.add(new BarEntry(5, 0));   // Sat
                    entries.add(new BarEntry(6, 0));   // Sun

                    // 4. Update the Chart
                    BarDataSet dataSet = new BarDataSet(entries, "XP Earned");
                    dataSet.setColor(Color.parseColor("#2962FF"));
                    dataSet.setValueTextColor(Color.BLACK);
                    dataSet.setValueTextSize(12f);

                    BarData data = new BarData(dataSet);
                    data.setBarWidth(0.6f);

                    barChart.setData(data);

                    String[] days = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
                    barChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(days));

                    barChart.invalidate(); // Refresh the view
                });
    }
}