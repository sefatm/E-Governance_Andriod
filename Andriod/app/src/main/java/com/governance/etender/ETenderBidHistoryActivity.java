package com.governance.etender;

import android.content.Intent;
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
import com.governance.etender.api.ETenderRetrofitClient;
import com.governance.etender.api.AdminSession;
import com.governance.etender.model.ETenderBid;

import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ETenderBidHistoryActivity extends AppCompatActivity {

    private RecyclerView rvBids;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_etender_bid_history);

        rvBids  = findViewById(R.id.rvBids);
        tvEmpty = findViewById(R.id.tvEmpty);
        rvBids.setLayoutManager(new LinearLayoutManager(this));

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        loadMyBids();
    }

    @Override protected void onResume() { super.onResume(); loadMyBids(); }

    private void loadMyBids() {
        String token = AdminSession.getToken(this);
        if (token == null) {
            // Citizen uses evoting_prefs token
            android.content.SharedPreferences prefs =
                    getSharedPreferences("evoting_prefs", MODE_PRIVATE);
            String raw = prefs.getString("auth_token", null);
            if (raw != null) token = "Bearer " + raw;
        }

        final String finalToken = token;
        ETenderRetrofitClient.getApiService().getAllBids(finalToken)
                .enqueue(new Callback<List<ETenderBid>>() {
                    @Override
                    public void onResponse(Call<List<ETenderBid>> call, Response<List<ETenderBid>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<ETenderBid> bids = response.body();
                            tvEmpty.setVisibility(bids.isEmpty() ? View.VISIBLE : View.GONE);
                            rvBids.setAdapter(new BidAdapter(bids));
                        }
                    }
                    @Override
                    public void onFailure(Call<List<ETenderBid>> call, Throwable t) {
                        Toast.makeText(ETenderBidHistoryActivity.this,
                                "Failed to load bid list.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // ── Adapter ────────────────────────────────────────────────────────────
    private class BidAdapter extends RecyclerView.Adapter<BidAdapter.VH> {
        private final List<ETenderBid> items;
        BidAdapter(List<ETenderBid> items) { this.items = items; }

        @Override
        public VH onCreateViewHolder(ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_bid_history, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(VH h, int pos) {
            ETenderBid bid = items.get(pos);
            h.tvCompany.setText(safe(bid.getCompanyName()));
            h.tvBidder.setText(safe(bid.getBidderName()));
            h.tvAmount.setText(String.format(Locale.US, "৳ %,.0f", bid.getBidAmount() != null ? bid.getBidAmount() : 0));
            h.tvDays.setText(bid.getCompletionDays() + " দিন");
            h.tvDate.setText(safe(bid.getSubmittedAt()));

            String status = safe(bid.getStatus());
            h.tvStatus.setText(status);
            int color;
            if ("AWARDED".equalsIgnoreCase(status))   color = 0xFF1D9E75;
            else if ("REJECTED".equalsIgnoreCase(status)) color = 0xFFE24B4A;
            else color = 0xFFEF9F27;
            h.tvStatus.setTextColor(color);

            Boolean isLowest = bid.getIsLowest();
            h.tvLowest.setVisibility(Boolean.TRUE.equals(isLowest) ? View.VISIBLE : View.GONE);

            h.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(ETenderBidHistoryActivity.this, ETenderDetailActivity.class);
                intent.putExtra("tender_id", bid.getTenderId());
                startActivity(intent);
            });
        }

        @Override public int getItemCount() { return items.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView tvCompany, tvBidder, tvAmount, tvDays, tvDate, tvStatus, tvLowest;
            VH(View v) {
                super(v);
                tvCompany  = v.findViewById(R.id.tvCompany);
                tvBidder   = v.findViewById(R.id.tvBidder);
                tvAmount   = v.findViewById(R.id.tvAmount);
                tvDays     = v.findViewById(R.id.tvDays);
                tvDate     = v.findViewById(R.id.tvDate);
                tvStatus   = v.findViewById(R.id.tvStatus);
                tvLowest   = v.findViewById(R.id.tvLowest);
            }
        }
    }

    private String safe(String s) { return s != null ? s : "-"; }
}
