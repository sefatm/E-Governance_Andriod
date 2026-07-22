package com.governance.familycard.admin;

import android.content.Intent;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.governance.R;
import com.governance.etender.api.AdminSession;
import com.governance.familycard.admin.adapter.DistributionLogAdapter;
import com.governance.familycard.admin.adapter.SessionHistoryAdapter;
import com.governance.familycard.api.TcbRetrofitClient;
import com.governance.familycard.model.DistributionLog;
import com.governance.familycard.model.DistributionSession;
import com.governance.familycard.model.SessionStatusResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// Note: tap any session row to view history by card — wired below
public class FamilyCardDistributionHistoryActivity extends AppCompatActivity {

    private RecyclerView rvSessions;
    private SwipeRefreshLayout swipeRefresh;
    private View layoutEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_familycard_distribution_history);

        rvSessions   = findViewById(R.id.rvSessions);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        layoutEmpty  = findViewById(R.id.layoutEmpty);

        rvSessions.setLayoutManager(new LinearLayoutManager(this));

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        View ivSearchByCard = findViewById(R.id.ivSearchByCard);
        if (ivSearchByCard != null) {
            ivSearchByCard.setOnClickListener(v ->
                    startActivity(new Intent(this, TcbCardHistoryActivity.class)));
        }

        swipeRefresh.setOnRefreshListener(this::loadSessions);
        loadSessions();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!AdminSession.isLoggedIn(this)) finish();
    }

    private void loadSessions() {
        swipeRefresh.setRefreshing(true);

        TcbRetrofitClient.getApiService().getAllSessions(AdminSession.getToken(this))
                .enqueue(new Callback<List<DistributionSession>>() {
                    @Override
                    public void onResponse(Call<List<DistributionSession>> call, Response<List<DistributionSession>> response) {
                        swipeRefresh.setRefreshing(false);
                        List<DistributionSession> sessions = response.isSuccessful() && response.body() != null
                                ? response.body() : new ArrayList<>();

                        if (sessions.isEmpty()) {
                            layoutEmpty.setVisibility(View.VISIBLE);
                            rvSessions.setVisibility(View.GONE);
                        } else {
                            layoutEmpty.setVisibility(View.GONE);
                            rvSessions.setVisibility(View.VISIBLE);
                            rvSessions.setAdapter(new SessionHistoryAdapter(sessions,
                                    (sessionId, rvLogs, tvNoLogs) -> loadSessionLogs(sessionId, rvLogs, tvNoLogs)));
                        }
                    }

                    @Override
                    public void onFailure(Call<List<DistributionSession>> call, Throwable t) {
                        swipeRefresh.setRefreshing(false);
                        Toast.makeText(FamilyCardDistributionHistoryActivity.this,
                                "Data load করতে সমস্যা হয়েছে।", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void loadSessionLogs(int sessionId, RecyclerView rvLogs, TextView tvNoLogs) {
        TcbRetrofitClient.getApiService().getSessionStatus(AdminSession.getToken(this), sessionId)
                .enqueue(new Callback<SessionStatusResponse>() {
                    @Override
                    public void onResponse(Call<SessionStatusResponse> call, Response<SessionStatusResponse> response) {
                        List<DistributionLog> logs = new ArrayList<>();
                        if (response.isSuccessful() && response.body() != null
                                && response.body().getLogs() != null) {
                            logs = response.body().getLogs();
                        }

                        if (logs.isEmpty()) {
                            tvNoLogs.setVisibility(View.VISIBLE);
                            rvLogs.setVisibility(View.GONE);
                        } else {
                            tvNoLogs.setVisibility(View.GONE);
                            rvLogs.setVisibility(View.VISIBLE);
                            // Most recent first
                            java.util.Collections.reverse(logs);
                            rvLogs.setAdapter(new DistributionLogAdapter(logs));
                        }
                    }

                    @Override
                    public void onFailure(Call<SessionStatusResponse> call, Throwable t) {
                        tvNoLogs.setVisibility(View.VISIBLE);
                        tvNoLogs.setText("Failed to load logs.");
                    }
                });
    }
}
