package com.governance.familycard.admin;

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
import com.governance.familycard.api.TcbRetrofitClient;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class TcbCardHistoryActivity extends AppCompatActivity {

    private TextInputEditText etCardNo;
    private MaterialButton btnSearch;
    private RecyclerView rvHistory;
    private TextView tvEmptyState, tvCardInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tcb_card_history);

        etCardNo     = findViewById(R.id.etCardNo);
        btnSearch    = findViewById(R.id.btnSearch);
        rvHistory    = findViewById(R.id.rvHistory);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        tvCardInfo   = findViewById(R.id.tvCardInfo);

        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        // Pre-fill if launched with cardNo extra
        String prefill = getIntent().getStringExtra("card_no");
        if (prefill != null) {
            etCardNo.setText(prefill);
            searchHistory(prefill);
        }

        btnSearch.setOnClickListener(v -> {
            String cardNo = etCardNo.getText() != null ? etCardNo.getText().toString().trim() : "";
            if (cardNo.isEmpty()) {
                Toast.makeText(this, "Please enter card number.", Toast.LENGTH_SHORT).show();
                return;
            }
            searchHistory(cardNo);
        });
    }

    private void searchHistory(String cardNo) {
        searchViaRetrofit(cardNo);
    }

    private void searchViaRetrofit(String cardNo) {
        TcbRetrofitClient.getApiService().getHistoryByCard(AdminSession.getToken(this), cardNo)
                .enqueue(new Callback<List<Map<String, Object>>>() {
                    @Override
                    public void onResponse(Call<List<Map<String, Object>>> call,
                                           Response<List<Map<String, Object>>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<Map<String, Object>> history = response.body();
                            tvEmptyState.setVisibility(history.isEmpty() ? View.VISIBLE : View.GONE);
                            rvHistory.setVisibility(history.isEmpty() ? View.GONE : View.VISIBLE);
                            if (!history.isEmpty()) {
                                tvCardInfo.setVisibility(View.VISIBLE);
                                tvCardInfo.setText("Card Number: " + cardNo + "  —  Total Distributions: " + history.size());
                            }
                            rvHistory.setAdapter(new HistoryAdapter(history));
                        } else {
                            tvEmptyState.setVisibility(View.VISIBLE);
                            rvHistory.setVisibility(View.GONE);
                        }
                    }
                    @Override
                    public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {
                        Toast.makeText(TcbCardHistoryActivity.this, "No data found.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // ── Adapter ────────────────────────────────────────────────────────────
    private static class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.VH> {
        private final List<Map<String, Object>> items;
        HistoryAdapter(List<Map<String, Object>> items) { this.items = items; }

        @Override
        public VH onCreateViewHolder(ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_tcb_history, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(VH h, int pos) {
            Map<String, Object> item = items.get(pos);
            h.tvCycleMonth.setText(str(item.get("cycleMonth")));
            h.tvDealerName.setText("Dealer: " + str(item.get("dealerName")));
            h.tvWard.setText("Ward: " + str(item.get("ward")));
            h.tvDistributedAt.setText(str(item.get("distributedAt")));
            h.tvItems.setText(buildItemSummary(item));
        }

        private String buildItemSummary(Map<String, Object> item) {
            StringBuilder sb = new StringBuilder();
            if (item.get("oilLitre") != null)   sb.append("Oil: ").append(item.get("oilLitre")).append(" L  ");
            if (item.get("riceKg") != null)      sb.append("Rice: ").append(item.get("riceKg")).append(" KG  ");
            if (item.get("lentilKg") != null)    sb.append("Pulse: ").append(item.get("lentilKg")).append(" KG  ");
            if (item.get("sugarKg") != null)     sb.append("Sugar: ").append(item.get("sugarKg")).append(" KG");
            return sb.length() > 0 ? sb.toString().trim() : "—";
        }

        @Override public int getItemCount() { return items.size(); }

        static class VH extends RecyclerView.ViewHolder {
            TextView tvCycleMonth, tvDealerName, tvWard, tvDistributedAt, tvItems;
            VH(View v) {
                super(v);
                tvCycleMonth   = v.findViewById(R.id.tvCycleMonth);
                tvDealerName   = v.findViewById(R.id.tvDealerName);
                tvWard         = v.findViewById(R.id.tvWard);
                tvDistributedAt = v.findViewById(R.id.tvDistributedAt);
                tvItems        = v.findViewById(R.id.tvItems);
            }
        }
    }

    private static String str(Object o) { return o != null ? o.toString() : "-"; }
}
