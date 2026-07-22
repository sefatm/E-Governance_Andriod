package com.governance.health.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.governance.R;
import com.governance.etender.api.AdminSession;
import com.governance.health.admin.adapter.AdminEpiChildAdapter;
import com.governance.health.api.HealthRetrofitClient;
import com.governance.health.model.EpiChild;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EpiRegistrationsActivity extends AppCompatActivity {

    private RecyclerView rvList;
    private SwipeRefreshLayout swipeRefresh;
    private TextView tabPending, tabAll, tvEmptyText;
    private View layoutEmpty;

    private boolean showPendingOnly = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_epi_registrations);

        rvList       = findViewById(R.id.rvList);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        tabPending   = findViewById(R.id.tabPending);
        tabAll       = findViewById(R.id.tabAll);
        tvEmptyText  = findViewById(R.id.tvEmptyText);
        layoutEmpty  = findViewById(R.id.layoutEmpty);

        rvList.setLayoutManager(new LinearLayoutManager(this));

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        tabPending.setOnClickListener(v -> selectTab(true));
        tabAll.setOnClickListener(v -> selectTab(false));

        swipeRefresh.setOnRefreshListener(this::loadChildren);

        loadChildren();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!AdminSession.isLoggedIn(this)) {
            finish();
        }
    }

    private void selectTab(boolean pendingOnly) {
        showPendingOnly = pendingOnly;

        if (pendingOnly) {
            tabPending.setBackgroundResource(R.drawable.bg_tab_selected_health);
            tabPending.setTextColor(getResources().getColor(R.color.module_health));
            tabPending.setTypeface(null, android.graphics.Typeface.BOLD);
            tabAll.setBackground(null);
            tabAll.setTextColor(getResources().getColor(R.color.text_secondary));
            tabAll.setTypeface(null, android.graphics.Typeface.NORMAL);
        } else {
            tabAll.setBackgroundResource(R.drawable.bg_tab_selected_health);
            tabAll.setTextColor(getResources().getColor(R.color.module_health));
            tabAll.setTypeface(null, android.graphics.Typeface.BOLD);
            tabPending.setBackground(null);
            tabPending.setTextColor(getResources().getColor(R.color.text_secondary));
            tabPending.setTypeface(null, android.graphics.Typeface.NORMAL);
        }

        loadChildren();
    }

    private void loadChildren() {
        swipeRefresh.setRefreshing(true);
        String token = AdminSession.getToken(this);

        Call<List<EpiChild>> call = showPendingOnly
                ? HealthRetrofitClient.getApiService().getPendingChildren(token)
                : HealthRetrofitClient.getApiService().getAllChildren(token);

        call.enqueue(new Callback<List<EpiChild>>() {
            @Override
            public void onResponse(Call<List<EpiChild>> call, Response<List<EpiChild>> response) {
                swipeRefresh.setRefreshing(false);
                List<EpiChild> children = response.isSuccessful() && response.body() != null
                        ? response.body() : new ArrayList<>();

                if (children.isEmpty()) {
                    tvEmptyText.setText(showPendingOnly ? "No pending registrations" : "No registrations found");
                    layoutEmpty.setVisibility(View.VISIBLE);
                    rvList.setVisibility(View.GONE);
                } else {
                    layoutEmpty.setVisibility(View.GONE);
                    rvList.setVisibility(View.VISIBLE);
                    rvList.setAdapter(new AdminEpiChildAdapter(children, new AdminEpiChildAdapter.Listener() {
                        @Override
                        public void onApprove(EpiChild child) {
                            new AlertDialog.Builder(EpiRegistrationsActivity.this)
                                    .setTitle("Approve Registration")
                                    .setMessage("Do you want to approve EPI registration for " +
                                            (child.getChildName() != null ? child.getChildName() : "this child") + "?")
                                    .setPositiveButton("Approve", (dialog, which) -> approveChild(child))
                                    .setNegativeButton("Cancel", null)
                                    .show();
                        }

                        @Override
                        public void onClick(EpiChild child) {
                            if (child.getId() != null && "Approved".equalsIgnoreCase(child.getStatus())) {
                                Intent intent = new Intent(EpiRegistrationsActivity.this, EpiVaccinateActivity.class);
                                intent.putExtra("child_id", child.getId());
                                startActivity(intent);
                            }
                        }
                    }));
                }
            }

            @Override
            public void onFailure(Call<List<EpiChild>> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                Toast.makeText(EpiRegistrationsActivity.this, "Failed to load data.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void approveChild(EpiChild child) {
        if (child.getId() == null) return;

        HealthRetrofitClient.getApiService().approveChild(AdminSession.getToken(this), child.getId())
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override
                    public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(EpiRegistrationsActivity.this, "Registration approved.", Toast.LENGTH_SHORT).show();
                            loadChildren();
                        } else {
                            Toast.makeText(EpiRegistrationsActivity.this, "Failed to approve.", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                        Toast.makeText(EpiRegistrationsActivity.this, "Server connection failed.", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
