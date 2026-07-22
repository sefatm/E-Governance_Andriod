package com.governance.activity;

import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.governance.R;
import com.governance.adapter.ResultAdapter;
import com.governance.api.RetrofitClient;
import com.governance.etender.api.AdminSession;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ResultActivity extends AppCompatActivity {

    private static final String TAG = "ResultActivity";

    private PieChart pieChart;
    private BarChart barChart;
    private RecyclerView rvResults;

    private int    electionId   = -1;   // FIX: -1 দিয়ে রাখো — intent না পেলে বুঝবে
    private String electionName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        // ── Intent থেকে election_id নাও ─────────────────────────────────────
        // FIX: default 1 → -1; invalid id দিয়ে API call করা ঠেকানো হচ্ছে
        electionId   = getIntent().getIntExtra("election_id", -1);
        electionName = getIntent().getStringExtra("election_name") != null
                     ? getIntent().getStringExtra("election_name") : "";

        if (electionId == -1) {
            Toast.makeText(this, "Election ID not found.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        pieChart  = findViewById(R.id.pieChart);
        barChart  = findViewById(R.id.barChart);
        rvResults = findViewById(R.id.rvResults);
        rvResults.setLayoutManager(new LinearLayoutManager(this));

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        loadResults();
    }

    private void loadResults() {

        // ── FIX: AdminSession-এ citizen token-ও save হয় (LoginActivity দেখো) ─
        // LoginActivity → AdminSession.save(...) call করে, তাই getToken() সঠিক।
        // কিন্তু token null হলে early-exit করো — silent fail ঠেকাও।
        String token = AdminSession.getToken(this);

        if (token == null || token.isEmpty()) {
            Toast.makeText(this,
                    "Session expired. Please login again.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        Log.d(TAG, "Loading result for electionId=" + electionId);

        RetrofitClient.getApiService().getResult(token, electionId).enqueue(
                new Callback<List<Map<String, Object>>>() {

                    @Override
                    public void onResponse(
                            Call<List<Map<String, Object>>> call,
                            Response<List<Map<String, Object>>> response) {

                        // ── FIX: আগে শুধু return করত — এখন কারণ দেখাচ্ছে ────
                        if (!response.isSuccessful()) {
                            int code = response.code();
                            Log.e(TAG, "Result API failed: HTTP " + code);
                            String msg = code == 401
                                    ? "Unauthorized. Please login again."
                                    : "Result not loaded (HTTP " + code + ").";
                            Toast.makeText(ResultActivity.this, msg, Toast.LENGTH_LONG).show();
                            return;
                        }

                        if (response.body() == null || response.body().isEmpty()) {
                            Toast.makeText(ResultActivity.this,
                                    "No votes have been cast in this election yet.",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        List<Map<String, Object>> results = response.body();
                        Log.d(TAG, "Results received: " + results.size() + " candidates");

                        // ── Winner ────────────────────────────────────────────
                        Map<String, Object> winner = results.get(0);
                        safeSetText(R.id.tvWinnerName,    String.valueOf(winner.get("name")));
                        safeSetText(R.id.tvWinnerParty,   String.valueOf(winner.get("party")));
                        safeSetText(R.id.tvWinnerPercent, winner.get("percent") + "%");

                        // ── Stats ─────────────────────────────────────────────
                        int totalVotes = results.stream()
                                .mapToInt(r -> ((Number) r.get("votes")).intValue()).sum();
                        safeSetText(R.id.tvTotalVotes,     String.format("%,d", totalVotes));
                        safeSetText(R.id.tvCandidateCount, String.valueOf(results.size()));

                        // ── Result list adapter ───────────────────────────────
                        rvResults.setAdapter(new ResultAdapter(results));

                        // ── Charts ────────────────────────────────────────────
                        buildPieChart(results);
                        buildBarChart(results);
                    }

                    @Override
                    public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {
                        Log.e(TAG, "Network error: " + t.getMessage(), t);
                        Toast.makeText(ResultActivity.this,
                                "Network error: " + t.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }

    // ── Helper: null-safe setText ─────────────────────────────────────────────
    private void safeSetText(int viewId, String text) {
        TextView tv = findViewById(viewId);
        if (tv != null) tv.setText(text != null ? text : "—");
    }

    private void buildPieChart(List<Map<String, Object>> results) {
        ArrayList<PieEntry> entries = new ArrayList<>();
        int[] colors = {0xFF1A6EF5, 0xFF4CAF50, 0xFFFF9800, 0xFF9C27B0, 0xFFF44336};

        for (Map<String, Object> r : results) {
            entries.add(new PieEntry(
                    ((Number) r.get("votes")).floatValue(),
                    String.valueOf(r.get("name"))));
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(colors);
        dataSet.setValueTextColor(0xFFFFFFFF);
        dataSet.setValueTextSize(12f);

        PieData data = new PieData(dataSet);

        pieChart.setData(data);
        pieChart.setBackgroundColor(0xFF112240);
        pieChart.setHoleColor(0xFF0D1F3C);
        pieChart.setHoleRadius(48f);
        pieChart.setTransparentCircleRadius(55f);
        pieChart.getDescription().setEnabled(false);
        pieChart.getLegend().setTextColor(0xFF8AA8C8);
        pieChart.animateY(1000);
        pieChart.invalidate();
    }

    private void buildBarChart(List<Map<String, Object>> results) {
        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String>   labels  = new ArrayList<>();

        for (int i = 0; i < results.size(); i++) {
            Map<String, Object> r = results.get(i);
            entries.add(new BarEntry(i, ((Number) r.get("votes")).floatValue()));
            labels.add(String.valueOf(r.get("name")));
        }

        BarDataSet dataSet = new BarDataSet(entries, "Votes");
        dataSet.setColor(0xFF1A6EF5);
        dataSet.setValueTextColor(0xFFE8F4FF);
        dataSet.setValueTextSize(11f);

        BarData data = new BarData(dataSet);
        data.setBarWidth(0.5f);

        barChart.setData(data);
        barChart.setBackgroundColor(0xFF112240);
        barChart.getDescription().setEnabled(false);
        barChart.getLegend().setTextColor(0xFF8AA8C8);
        barChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        barChart.getXAxis().setTextColor(0xFF8AA8C8);
        barChart.getAxisLeft().setTextColor(0xFF8AA8C8);
        barChart.getAxisRight().setEnabled(false);
        barChart.animateY(1000);
        barChart.invalidate();
    }
}
