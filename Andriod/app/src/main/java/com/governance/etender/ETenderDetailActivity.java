package com.governance.etender;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.governance.R;
import com.governance.etender.api.ETenderRetrofitClient;
import com.governance.etender.model.ETenderBid;
import com.governance.etender.model.ETenderNotice;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ETenderDetailActivity extends AppCompatActivity {

    private int tenderId;

    private TextView tvTenderNo, tvStatus, tvTitle, tvDescription, tvEstimatedCost,
            tvEmdAmount, tvStartDate, tvEndDate, tvWorkLocation, tvBidInfo;

    private TextInputEditText etBidderName, etCompanyName, etNid, etMobile, etEmail,
            etBidAmount, etCompletionDays, etExperienceYears, etEmdReceiptNo, etPreviousWorks;

    private MaterialButton btnSubmitBid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_etender_detail);

        tenderId = getIntent().getIntExtra("tender_id", -1);

        tvTenderNo      = findViewById(R.id.tvTenderNo);
        tvStatus        = findViewById(R.id.tvStatus);
        tvTitle         = findViewById(R.id.tvTitle);
        tvDescription   = findViewById(R.id.tvDescription);
        tvEstimatedCost = findViewById(R.id.tvEstimatedCost);
        tvEmdAmount     = findViewById(R.id.tvEmdAmount);
        tvStartDate     = findViewById(R.id.tvStartDate);
        tvEndDate       = findViewById(R.id.tvEndDate);
        tvWorkLocation  = findViewById(R.id.tvWorkLocation);
        tvBidInfo       = findViewById(R.id.tvBidInfo);

        etBidderName      = findViewById(R.id.etBidderName);
        etCompanyName     = findViewById(R.id.etCompanyName);
        etNid             = findViewById(R.id.etNid);
        etMobile          = findViewById(R.id.etMobile);
        etEmail           = findViewById(R.id.etEmail);
        etBidAmount       = findViewById(R.id.etBidAmount);
        etCompletionDays  = findViewById(R.id.etCompletionDays);
        etExperienceYears = findViewById(R.id.etExperienceYears);
        etEmdReceiptNo    = findViewById(R.id.etEmdReceiptNo);
        etPreviousWorks   = findViewById(R.id.etPreviousWorks);
        btnSubmitBid      = findViewById(R.id.btnSubmitBid);

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        btnSubmitBid.setOnClickListener(v -> submitBid());

        loadDetails();
        loadBidCount();
        loadLowestBid();
    }

    private void loadDetails() {
        ETenderRetrofitClient.getApiService().getNoticeById(tenderId).enqueue(new Callback<ETenderNotice>() {
            @Override
            public void onResponse(Call<ETenderNotice> call, Response<ETenderNotice> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ETenderNotice n = response.body();
                    tvTenderNo.setText(getString(R.string.tender_no) + ": " + (n.getTenderNo() != null ? n.getTenderNo() : "-"));
                    tvTitle.setText(n.getTitle());
                    tvDescription.setText(n.getDescription() != null ? n.getDescription() : "");
                    tvStartDate.setText(n.getStartDate() != null ? n.getStartDate() : "-");
                    tvEndDate.setText(n.getEndDate() != null ? n.getEndDate() : "-");
                    tvWorkLocation.setText(n.getWorkLocation() != null ? n.getWorkLocation() : "-");
                    tvStatus.setText(n.getStatus() != null ? n.getStatus() : "Open");

                    if (n.getBidCount() != null) {
                        tvBidInfo.setText(getString(R.string.bid_info_text, n.getBidCount()));
                    }

                    if (n.getLowestBid() != null) {
                        TextView tvLowest = findViewById(R.id.tvLowestBid);
                        if (tvLowest != null) {
                            tvLowest.setVisibility(android.view.View.VISIBLE);
                            tvLowest.setText(getString(R.string.lowest_bid_text, String.format(Locale.US, "%,.0f", n.getLowestBid())));
                        }
                    }

                    if (n.getEstimatedCost() != null) {
                        tvEstimatedCost.setText(String.format(Locale.US, "৳ %,.0f", n.getEstimatedCost()));
                    } else {
                        tvEstimatedCost.setText("-");
                    }
                    if (n.getEmdAmount() != null) {
                        tvEmdAmount.setText(String.format(Locale.US, "৳ %,.0f", n.getEmdAmount()));
                    } else {
                        tvEmdAmount.setText("-");
                    }

                    if (!"Open".equalsIgnoreCase(n.getStatus())) {
                        tvStatus.setTextColor(getResources().getColor(R.color.error_red));
                        tvStatus.setBackgroundResource(R.drawable.bg_badge_rejected);
                        btnSubmitBid.setEnabled(false);
                        btnSubmitBid.setText(getString(R.string.tender_closed));
                        btnSubmitBid.setBackgroundTintList(
                                android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.text_hint)));
                    }
                }
            }

            @Override
            public void onFailure(Call<ETenderNotice> call, Throwable t) {
                Toast.makeText(ETenderDetailActivity.this, "Failed to load data.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadLowestBid() {
        if (tenderId < 0) return;
        ETenderRetrofitClient.getApiService().getLowestBid(tenderId)
                .enqueue(new retrofit2.Callback<java.util.Map<String, Object>>() {
                    @Override
                    public void onResponse(retrofit2.Call<java.util.Map<String, Object>> call,
                                           retrofit2.Response<java.util.Map<String, Object>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Object amount = response.body().get("lowestBid");
                            android.widget.TextView tvLowest = findViewById(R.id.tvLowestBid);
                            if (tvLowest != null && amount != null) {
                                tvLowest.setVisibility(android.view.View.VISIBLE);
                                tvLowest.setText(getString(R.string.lowest_bid_text, String.format(java.util.Locale.US, "%,.0f", Double.parseDouble(amount.toString()))));
                            }
                        }
                    }
                    @Override
                    public void onFailure(retrofit2.Call<java.util.Map<String, Object>> call, Throwable t) {}
                });
    }

    private void loadBidCount() {
        ETenderRetrofitClient.getApiService().getBidCount(tenderId).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Object count = response.body().get("count");
                    int c = (count != null ? ((Number) count).intValue() : 0);
                    tvBidInfo.setText(getString(R.string.bid_info_text, c));
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) { }
        });
    }

    private void submitBid() {
        if (!com.governance.etender.api.AdminSession.isLoggedIn(this)) {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Login Required")
                    .setMessage("Please login first to submit a bid.")
                    .setPositiveButton("Login", (dialog, which) -> {
                        Intent intent = new Intent(this, com.governance.activity.LoginActivity.class);
                        startActivity(intent);
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            return;
        }

        String bidderName  = textOf(etBidderName);
        String companyName = textOf(etCompanyName);
        String nid         = textOf(etNid);
        String mobile      = textOf(etMobile);
        String email       = textOf(etEmail);
        String bidAmountStr = textOf(etBidAmount);
        String completionDaysStr = textOf(etCompletionDays);
        String experienceYearsStr = textOf(etExperienceYears);
        String emdReceiptNo = textOf(etEmdReceiptNo);
        String previousWorks = textOf(etPreviousWorks);

        if (bidderName.isEmpty()) { etBidderName.setError("Required"); return; }
        if (companyName.isEmpty()) { etCompanyName.setError("Required"); return; }
        if (nid.isEmpty()) { etNid.setError("Required"); return; }
        if (mobile.isEmpty()) { etMobile.setError("Required"); return; }
        if (email.isEmpty()) { etEmail.setError("Required"); return; }
        if (bidAmountStr.isEmpty()) { etBidAmount.setError("Required"); return; }
        if (completionDaysStr.isEmpty()) { etCompletionDays.setError("Required"); return; }
        if (experienceYearsStr.isEmpty()) { etExperienceYears.setError("Required"); return; }

        ETenderBid bid = new ETenderBid();
        bid.setTenderId(tenderId);
        bid.setBidderName(bidderName);
        bid.setCompanyName(companyName);
        bid.setNid(nid);
        bid.setMobile(mobile);
        bid.setEmail(email);
        bid.setBidAmount(Double.parseDouble(bidAmountStr));
        bid.setCompletionDays(Integer.parseInt(completionDaysStr));
        bid.setExperienceYears(Integer.parseInt(experienceYearsStr));
        bid.setEmdReceiptNo(emdReceiptNo.isEmpty() ? null : emdReceiptNo);
        bid.setPreviousWorks(previousWorks.isEmpty() ? null : previousWorks);

        btnSubmitBid.setEnabled(false);
        btnSubmitBid.setText("Submitting...");

        ETenderRetrofitClient.getApiService().submitBid(com.governance.etender.api.AdminSession.getToken(this), bid).enqueue(new Callback<ETenderBid>() {
            @Override
            public void onResponse(Call<ETenderBid> call, Response<ETenderBid> response) {
                btnSubmitBid.setEnabled(true);
                btnSubmitBid.setText(getString(R.string.submit_bid));
                if (response.isSuccessful()) {
                    Toast.makeText(ETenderDetailActivity.this, "Bid submitted successfully.", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    String msg = "Failed to submit bid.";
                    try {
                        if (response.errorBody() != null) {
                            String errJson = response.errorBody().string();
                            org.json.JSONObject obj = new org.json.JSONObject(errJson);
                            if (obj.has("message")) msg = obj.getString("message");
                        }
                    } catch (Exception ignored) { }
                    Toast.makeText(ETenderDetailActivity.this, msg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ETenderBid> call, Throwable t) {
                btnSubmitBid.setEnabled(true);
                btnSubmitBid.setText(getString(R.string.submit_bid));
                Toast.makeText(ETenderDetailActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private String textOf(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}
