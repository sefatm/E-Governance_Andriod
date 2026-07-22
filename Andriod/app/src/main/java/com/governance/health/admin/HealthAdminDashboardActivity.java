package com.governance.health.admin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.governance.R;
import com.governance.etender.api.AdminSession;
import com.governance.health.api.HealthRetrofitClient;
import com.governance.health.model.EpiChild;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HealthAdminDashboardActivity extends AppCompatActivity {

    private TextView tvAdminName, tvPendingCount, tvTotalCount, tvDueCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_health_admin_dashboard);

        tvAdminName    = findViewById(R.id.tvAdminName);
        tvPendingCount = findViewById(R.id.tvPendingCount);
        tvTotalCount   = findViewById(R.id.tvTotalCount);
        tvDueCount     = findViewById(R.id.tvDueCount);

        tvAdminName.setText(AdminSession.getName(this));

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        android.view.View ivLogout = findViewById(R.id.ivLogout);
        if (ivLogout != null) ivLogout.setOnClickListener(v -> finish());

        findViewById(R.id.cardRegistrations).setOnClickListener(v ->
                startActivity(new Intent(this, EpiRegistrationsActivity.class)));

        findViewById(R.id.cardVaccinate).setOnClickListener(v ->
                startActivity(new Intent(this, EpiVaccinateActivity.class)));

        android.view.View cardStats = findViewById(R.id.cardStats);
        if (cardStats != null) {
            cardStats.setOnClickListener(v ->
                    startActivity(new Intent(this, EpiStatsActivity.class)));
        }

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

        HealthRetrofitClient.getApiService().getStats(token).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> stats = response.body();
                    tvTotalCount.setText(numStr(stats.get("totalChildren")));

                    long dueSoon = numLong(stats.get("dueSoon"));
                    long overdue = numLong(stats.get("overdueCount"));
                    tvDueCount.setText(String.valueOf(dueSoon + overdue));
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) { }
        });

        HealthRetrofitClient.getApiService().getPendingChildren(token).enqueue(new Callback<List<EpiChild>>() {
            @Override
            public void onResponse(Call<List<EpiChild>> call, Response<List<EpiChild>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    tvPendingCount.setText(String.valueOf(response.body().size()));
                }
            }

            @Override
            public void onFailure(Call<List<EpiChild>> call, Throwable t) { }
        });
    }

    private String numStr(Object value) {
        if (value == null) return "0";
        return String.valueOf(((Number) value).longValue());
    }

    private long numLong(Object value) {
        if (value == null) return 0;
        return ((Number) value).longValue();
    }
}
