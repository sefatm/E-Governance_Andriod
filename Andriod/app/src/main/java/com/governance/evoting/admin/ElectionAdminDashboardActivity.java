package com.governance.evoting.admin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.governance.R;
import com.governance.etender.api.AdminSession;
import com.governance.evoting.admin.api.ElectionAdminRetrofitClient;
import com.governance.evoting.admin.model.AdminElection;
import com.governance.evoting.admin.model.AdminNominee;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ElectionAdminDashboardActivity extends AppCompatActivity {

    private TextView tvAdminName, tvElectionCount, tvNomineeCount, tvActiveCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_election_admin_dashboard);

        tvAdminName     = findViewById(R.id.tvAdminName);
        tvElectionCount = findViewById(R.id.tvElectionCount);
        tvNomineeCount  = findViewById(R.id.tvNomineeCount);
        tvActiveCount   = findViewById(R.id.tvActiveCount);

        tvAdminName.setText(AdminSession.getName(this));

        // E-Voting module branding: Election Commission logo (not the generic
        // govt logo) — downsized via Glide for both the header avatar and watermark.
        ImageView ivWatermark = findViewById(R.id.ivGovtWatermark);
        if (ivWatermark != null) {
            Glide.with(this)
                 .load(R.drawable.election_commission)
                 .override(280, 280)
                 .into(ivWatermark);
        }

        ImageView ivHeaderLogo = findViewById(R.id.ivGovtLogoHeader);
        if (ivHeaderLogo != null) {
            Glide.with(this)
                 .load(R.drawable.election_commission)
                 .override(120, 120)
                 .into(ivHeaderLogo);
        }

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        findViewById(R.id.cardElections).setOnClickListener(v ->
                startActivity(new Intent(this, ElectionListAdminActivity.class)));

        findViewById(R.id.cardNominees).setOnClickListener(v ->
                startActivity(new Intent(this, NomineeApprovalActivity.class)));

        findViewById(R.id.cardResults).setOnClickListener(v ->
                startActivity(new Intent(this, ElectionResultsAdminActivity.class)));

        // Voter Management
        android.view.View cardVoters = findViewById(R.id.cardVoters);
        if (cardVoters != null) {
            cardVoters.setOnClickListener(v ->
                    startActivity(new Intent(this, VoterManagementActivity.class)));
        }

        // Citizen Voting Portal — preview the citizen voting screen directly
        findViewById(R.id.cardCitizenVote).setOnClickListener(v ->
                startActivity(new Intent(this, com.governance.activity.ElectionListActivity.class)));

        loadStats();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!AdminSession.isLoggedIn(this)) finish();
        loadStats();
    }

    private void loadStats() {
        String token = AdminSession.getToken(this);

        ElectionAdminRetrofitClient.getApiService().getAllElections(token)
                .enqueue(new Callback<List<AdminElection>>() {
                    @Override
                    public void onResponse(Call<List<AdminElection>> call, Response<List<AdminElection>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<AdminElection> elections = response.body();
                            tvElectionCount.setText(String.valueOf(elections.size()));
                            long active = elections.stream()
                                    .filter(e -> "ACTIVE".equalsIgnoreCase(e.getStatus()))
                                    .count();
                            tvActiveCount.setText(String.valueOf(active));
                        }
                    }
                    @Override
                    public void onFailure(Call<List<AdminElection>> call, Throwable t) { }
                });

        ElectionAdminRetrofitClient.getApiService().getAllNominees(token)
                .enqueue(new Callback<List<AdminNominee>>() {
                    @Override
                    public void onResponse(Call<List<AdminNominee>> call, Response<List<AdminNominee>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            tvNomineeCount.setText(String.valueOf(response.body().size()));
                        }
                    }
                    @Override
                    public void onFailure(Call<List<AdminNominee>> call, Throwable t) { }
                });
    }
}
