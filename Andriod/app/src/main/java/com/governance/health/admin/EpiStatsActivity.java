package com.governance.health.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.governance.R;
import com.governance.etender.api.AdminSession;
import com.governance.health.api.HealthRetrofitClient;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EpiStatsActivity extends AppCompatActivity {

    private TextView tvTotal, tvPending, tvApproved, tvDueSoon, tvOverdue, tvCompleted;
    private RecyclerView rvUpcoming, rvMissed;
    private View cardUpcoming, cardMissed;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_epi_stats);

        tvTotal     = findViewById(R.id.tvTotal);
        tvPending   = findViewById(R.id.tvPending);
        tvApproved  = findViewById(R.id.tvApproved);
        tvDueSoon   = findViewById(R.id.tvDueSoon);
        tvOverdue   = findViewById(R.id.tvOverdue);
        tvCompleted = findViewById(R.id.tvCompleted);
        rvUpcoming  = findViewById(R.id.rvUpcoming);
        rvMissed    = findViewById(R.id.rvMissed);
        cardUpcoming = findViewById(R.id.cardUpcoming);
        cardMissed   = findViewById(R.id.cardMissed);

        rvUpcoming.setLayoutManager(new LinearLayoutManager(this));
        rvMissed.setLayoutManager(new LinearLayoutManager(this));

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        loadStats();
        loadUpcoming();
        loadMissed();
    }

    private void loadStats() {
        String token = AdminSession.getToken(this);
        HealthRetrofitClient.getApiService().getStats(token)
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override
                    public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Map<String, Object> s = response.body();
                            tvTotal.setText(numStr(s.get("totalChildren")));
                            tvPending.setText(numStr(s.get("pendingCount")));
                            tvApproved.setText(numStr(s.get("approvedCount")));
                            tvDueSoon.setText(numStr(s.get("dueSoon")));
                            tvOverdue.setText(numStr(s.get("overdueCount")));
                            tvCompleted.setText(numStr(s.get("completedCount")));
                        }
                    }
                    @Override
                    public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                        Toast.makeText(EpiStatsActivity.this, "Failed to load statistics.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void loadUpcoming() {
        String token = AdminSession.getToken(this);
        HealthRetrofitClient.getApiService().getUpcoming(token)
                .enqueue(new Callback<List<Map<String, Object>>>() {
                    @Override
                    public void onResponse(Call<List<Map<String, Object>>> call,
                                           Response<List<Map<String, Object>>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<Map<String, Object>> list = response.body();
                            cardUpcoming.setVisibility(list.isEmpty() ? View.GONE : View.VISIBLE);
                            rvUpcoming.setAdapter(new VaccScheduleAdapter(list, false));
                        }
                    }
                    @Override
                    public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {}
                });
    }

    private void loadMissed() {
        String token = AdminSession.getToken(this);
        HealthRetrofitClient.getApiService().getMissed(token)
                .enqueue(new Callback<List<Map<String, Object>>>() {
                    @Override
                    public void onResponse(Call<List<Map<String, Object>>> call,
                                           Response<List<Map<String, Object>>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<Map<String, Object>> list = response.body();
                            cardMissed.setVisibility(list.isEmpty() ? View.GONE : View.VISIBLE);
                            rvMissed.setAdapter(new VaccScheduleAdapter(list, true));
                        }
                    }
                    @Override
                    public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {}
                });
    }

    // ── Inline adapter for upcoming/missed lists ─────────────────────────────
    private static class VaccScheduleAdapter
            extends RecyclerView.Adapter<VaccScheduleAdapter.VH> {

        private final List<Map<String, Object>> items;
        private final boolean isMissed;

        VaccScheduleAdapter(List<Map<String, Object>> items, boolean isMissed) {
            this.items = items;
            this.isMissed = isMissed;
        }

        @Override
        public VH onCreateViewHolder(ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_vacc_schedule, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(VH h, int pos) {
            Map<String, Object> item = items.get(pos);
            h.tvChildName.setText(str(item.get("childName")));
            h.tvVaccineName.setText(str(item.get("vaccineName")));
            h.tvScheduledDate.setText(str(item.get("scheduledDate")));
            h.tvCardNo.setText(h.itemView.getContext().getString(R.string.card_number_label, str(item.get("cardNo"))));
            if (isMissed) {
                h.tvScheduledDate.setTextColor(0xFFE24B4A);
            }
        }

        @Override public int getItemCount() { return items.size(); }

        static class VH extends RecyclerView.ViewHolder {
            TextView tvChildName, tvVaccineName, tvScheduledDate, tvCardNo;
            VH(View v) {
                super(v);
                tvChildName    = v.findViewById(R.id.tvChildName);
                tvVaccineName  = v.findViewById(R.id.tvVaccineName);
                tvScheduledDate = v.findViewById(R.id.tvScheduledDate);
                tvCardNo       = v.findViewById(R.id.tvCardNo);
            }
        }
    }

    private String numStr(Object v) {
        if (v == null) return "0";
        try { return String.valueOf(((Number) v).longValue()); }
        catch (Exception e) { return v.toString(); }
    }

    private static String str(Object o) { return o != null ? o.toString() : "-"; }
}
