package com.governance.familycard.admin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.governance.R;
import com.governance.etender.api.AdminSession;
import com.governance.familycard.api.FamilyCardRetrofitClient;
import com.governance.familycard.model.FamilyCard;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FamilyCardAdminDashboardActivity extends AppCompatActivity {

    private TextView tvAdminName, tvPendingCount, tvApprovedCount, tvRejectedCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_familycard_admin_dashboard);

        tvAdminName     = findViewById(R.id.tvAdminName);
        tvPendingCount  = findViewById(R.id.tvPendingCount);
        tvApprovedCount = findViewById(R.id.tvApprovedCount);
        tvRejectedCount = findViewById(R.id.tvRejectedCount);

        tvAdminName.setText(AdminSession.getName(this));

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        android.view.View ivLogout = findViewById(R.id.ivLogout);
        if (ivLogout != null) ivLogout.setOnClickListener(v -> finish());

        findViewById(R.id.cardApplications).setOnClickListener(v ->
                startActivity(new Intent(this, FamilyCardApplicationsActivity.class)));

        findViewById(R.id.cardDistribution).setOnClickListener(v ->
                startActivity(new Intent(this, FamilyCardDistributionActivity.class)));

        findViewById(R.id.cardStock).setOnClickListener(v ->
                startActivity(new Intent(this, FamilyCardStockActivity.class)));

        findViewById(R.id.cardHistory).setOnClickListener(v ->
                startActivity(new Intent(this, FamilyCardDistributionHistoryActivity.class)));

        loadStats();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!AdminSession.isLoggedIn(this)) {
            finish();
            return;
        }
        loadStats();
    }

    private void loadStats() {
        String token = AdminSession.getToken(this);
        FamilyCardRetrofitClient.getApiService().getAll(token).enqueue(new Callback<List<FamilyCard>>() {
            @Override
            public void onResponse(Call<List<FamilyCard>> call, Response<List<FamilyCard>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    int pending = 0, approved = 0, rejected = 0;
                    for (FamilyCard c : response.body()) {
                        String status = c.getStatus() != null ? c.getStatus() : "";
                        if ("Approved".equalsIgnoreCase(status)) approved++;
                        else if ("Rejected".equalsIgnoreCase(status)) rejected++;
                        else pending++;
                    }
                    tvPendingCount.setText(String.valueOf(pending));
                    tvApprovedCount.setText(String.valueOf(approved));
                    tvRejectedCount.setText(String.valueOf(rejected));
                }
            }

            @Override
            public void onFailure(Call<List<FamilyCard>> call, Throwable t) { }
        });
    }
}
