package com.governance.etender.admin;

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
import com.governance.etender.admin.adapter.AdminAwardAdapter;
import com.governance.etender.admin.adapter.AdminBidAdapter;
import com.governance.etender.admin.adapter.AdminNoticeAdapter;
import com.governance.etender.api.AdminSession;
import com.governance.etender.api.ETenderRetrofitClient;
import com.governance.etender.model.ETenderAward;
import com.governance.etender.model.ETenderBid;
import com.governance.etender.model.ETenderNotice;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ETenderAdminDashboardActivity extends AppCompatActivity {

    private static final int TAB_NOTICES = 0;
    private static final int TAB_BIDS = 1;
    private static final int TAB_AWARDS = 2;

    private RecyclerView rvList;
    private SwipeRefreshLayout swipeRefresh;
    private TextView tabNotices, tabBids, tabAwards, tvAdminName, tvEmptyText;
    private View layoutEmpty;
    private FloatingActionButton fabAdd;

    private int currentTab = TAB_NOTICES;

    private List<ETenderNotice> noticesCache = new ArrayList<>();
    private Map<Integer, String> tenderTitleMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_etender_admin_dashboard);

        rvList        = findViewById(R.id.rvList);
        swipeRefresh  = findViewById(R.id.swipeRefresh);
        tabNotices    = findViewById(R.id.tabNotices);
        tabBids       = findViewById(R.id.tabBids);
        tabAwards     = findViewById(R.id.tabAwards);
        tvAdminName   = findViewById(R.id.tvAdminName);
        tvEmptyText   = findViewById(R.id.tvEmptyText);
        layoutEmpty   = findViewById(R.id.layoutEmpty);
        fabAdd        = findViewById(R.id.fabAdd);

        rvList.setLayoutManager(new LinearLayoutManager(this));

        tvAdminName.setText(AdminSession.getName(this));

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        // ivLogout just goes back — full logout is handled in System Settings
        // We keep the icon but change it to back behavior to avoid session confusion
        View ivLogout = findViewById(R.id.ivLogout);
        if (ivLogout != null) ivLogout.setOnClickListener(v -> finish());

        tabNotices.setOnClickListener(v -> selectTab(TAB_NOTICES));
        tabBids.setOnClickListener(v -> selectTab(TAB_BIDS));
        tabAwards.setOnClickListener(v -> selectTab(TAB_AWARDS));

        swipeRefresh.setOnRefreshListener(this::loadCurrentTab);

        fabAdd.setOnClickListener(v -> {
            if (currentTab == TAB_NOTICES) {
                startActivity(new Intent(this, ETenderNoticeFormActivity.class));
            }
        });
        // Initial load happens in onResume(), which always runs right after onCreate()
        // and also runs again whenever this screen regains focus (e.g. after saving a notice).
    }

    private void selectTab(int tab) {
        currentTab = tab;

        resetTabStyle(tabNotices);
        resetTabStyle(tabBids);
        resetTabStyle(tabAwards);

        TextView selected = tab == TAB_NOTICES ? tabNotices : tab == TAB_BIDS ? tabBids : tabAwards;
        selected.setBackgroundResource(R.drawable.bg_tab_selected);
        selected.setTextColor(getResources().getColor(R.color.module_tender));
        selected.setTypeface(null, android.graphics.Typeface.BOLD);

        fabAdd.setVisibility(tab == TAB_NOTICES ? View.VISIBLE : View.GONE);

        loadCurrentTab();
    }

    private void resetTabStyle(TextView tab) {
        tab.setBackground(null);
        tab.setTextColor(getResources().getColor(R.color.text_secondary));
        tab.setTypeface(null, android.graphics.Typeface.NORMAL);
    }

    private void loadCurrentTab() {
        switch (currentTab) {
            case TAB_NOTICES: loadNotices(); break;
            case TAB_BIDS: loadBids(); break;
            case TAB_AWARDS: loadAwards(); break;
        }
    }

    private void loadNotices() {
        swipeRefresh.setRefreshing(true);
        ETenderRetrofitClient.getApiService().getAllNotices().enqueue(new Callback<List<ETenderNotice>>() {
            @Override
            public void onResponse(Call<List<ETenderNotice>> call, Response<List<ETenderNotice>> response) {
                swipeRefresh.setRefreshing(false);
                List<ETenderNotice> notices = response.isSuccessful() && response.body() != null
                        ? response.body() : new ArrayList<>();
                noticesCache = notices;
                updateTenderTitleMap(notices);

                if (notices.isEmpty()) {
                    showEmpty("No tender notices found");
                } else {
                    showList();
                    rvList.setAdapter(new AdminNoticeAdapter(notices, new AdminNoticeAdapter.Listener() {
                        @Override
                        public void onEdit(ETenderNotice notice) {
                            Intent intent = new Intent(ETenderAdminDashboardActivity.this, ETenderNoticeFormActivity.class);
                            intent.putExtra("notice_id", notice.getId());
                            intent.putExtra("tenderNo", notice.getTenderNo());
                            intent.putExtra("title", notice.getTitle());
                            intent.putExtra("category", notice.getCategory());
                            intent.putExtra("description", notice.getDescription());
                            if (notice.getEstimatedCost() != null) intent.putExtra("estimatedCost", notice.getEstimatedCost());
                            if (notice.getEmdAmount() != null) intent.putExtra("emdAmount", notice.getEmdAmount());
                            intent.putExtra("startDate", notice.getStartDate());
                            intent.putExtra("endDate", notice.getEndDate());
                            intent.putExtra("workLocation", notice.getWorkLocation());
                            startActivity(intent);
                        }

                        @Override
                        public void onToggleStatus(ETenderNotice notice) {
                            String newStatus = "Open".equalsIgnoreCase(notice.getStatus()) ? "Closed" : "Open";
                            Map<String, String> body = new HashMap<>();
                            body.put("status", newStatus);
                            ETenderRetrofitClient.getApiService()
                                    .updateNoticeStatus(AdminSession.getToken(ETenderAdminDashboardActivity.this), notice.getId(), body)
                                    .enqueue(new Callback<Map<String, Object>>() {
                                        @Override
                                        public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                                            if (response.isSuccessful()) {
                                                Toast.makeText(ETenderAdminDashboardActivity.this, "Status updated.", Toast.LENGTH_SHORT).show();
                                                loadNotices();
                                            } else {
                                                Toast.makeText(ETenderAdminDashboardActivity.this, "Update failed.", Toast.LENGTH_SHORT).show();
                                            }
                                        }

                                        @Override
                                        public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                                            Toast.makeText(ETenderAdminDashboardActivity.this, "Server connection failed.", Toast.LENGTH_SHORT).show();
                                        }
                                    });
                        }

                        @Override
                        public void onDelete(ETenderNotice notice) {
                            new AlertDialog.Builder(ETenderAdminDashboardActivity.this)
                                    .setTitle("Confirmation")
                                    .setMessage("Are you sure you want to delete this tender notice?")
                                    .setPositiveButton("Delete", (dialog, which) -> {
                                        ETenderRetrofitClient.getApiService()
                                                .deleteNotice(AdminSession.getToken(ETenderAdminDashboardActivity.this), notice.getId())
                                                .enqueue(new Callback<Map<String, Object>>() {
                                                    @Override
                                                    public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                                                        if (response.isSuccessful()) {
                                                            Toast.makeText(ETenderAdminDashboardActivity.this, "Deleted successfully.", Toast.LENGTH_SHORT).show();
                                                            loadNotices();
                                                        } else {
                                                            Toast.makeText(ETenderAdminDashboardActivity.this, "Deletion failed.", Toast.LENGTH_SHORT).show();
                                                        }
                                                    }

                                                    @Override
                                                    public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                                                        Toast.makeText(ETenderAdminDashboardActivity.this, "Server connection failed.", Toast.LENGTH_SHORT).show();
                                                    }
                                                });
                                    })
                                    .setNegativeButton("Cancel", null)
                                    .show();
                        }

                        @Override
                        public void onClick(ETenderNotice notice) {
                            // open bids tab filtered? for simplicity, just edit
                        }
                    }));
                }
            }

            @Override
            public void onFailure(Call<List<ETenderNotice>> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                Toast.makeText(ETenderAdminDashboardActivity.this, "Failed to load data.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ── Bids ─────────────────────────────────────────────────────────────────
    private void loadBids() {
        swipeRefresh.setRefreshing(true);
        ETenderRetrofitClient.getApiService().getAllBids(AdminSession.getToken(this)).enqueue(new Callback<List<ETenderBid>>() {
            @Override
            public void onResponse(Call<List<ETenderBid>> call, Response<List<ETenderBid>> response) {
                swipeRefresh.setRefreshing(false);
                List<ETenderBid> bids = response.isSuccessful() && response.body() != null
                        ? response.body() : new ArrayList<>();

                if (bids.isEmpty()) {
                    showEmpty("No bids submitted");
                } else {
                    showList();
                    rvList.setAdapter(new AdminBidAdapter(bids, tenderTitleMap, new AdminBidAdapter.Listener() {
                        @Override
                        public void onVerify(ETenderBid bid) {
                            boolean newVerified = !Boolean.TRUE.equals(bid.getDocVerified());
                            Map<String, Object> body = new HashMap<>();
                            body.put("docVerified", newVerified);
                            ETenderRetrofitClient.getApiService()
                                    .verifyDoc(AdminSession.getToken(ETenderAdminDashboardActivity.this), bid.getId(), body)
                                    .enqueue(new Callback<Map<String, Object>>() {
                                        @Override
                                        public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                                            if (response.isSuccessful()) {
                                                Toast.makeText(ETenderAdminDashboardActivity.this, "Document status updated.", Toast.LENGTH_SHORT).show();
                                                loadBids();
                                            } else {
                                                Toast.makeText(ETenderAdminDashboardActivity.this, "Update failed.", Toast.LENGTH_SHORT).show();
                                            }
                                        }

                                        @Override
                                        public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                                            Toast.makeText(ETenderAdminDashboardActivity.this, "Server connection failed.", Toast.LENGTH_SHORT).show();
                                        }
                                    });
                        }

                        @Override
                        public void onAward(ETenderBid bid) {
                            new AlertDialog.Builder(ETenderAdminDashboardActivity.this)
                                    .setTitle("Award Confirmation")
                                    .setMessage("Do you want to award this tender to " +
                                            (bid.getCompanyName() != null ? bid.getCompanyName() : "this company") + "?")
                                    .setPositiveButton("Confirm", (dialog, which) -> createAward(bid))
                                    .setNegativeButton("Cancel", null)
                                    .show();
                        }
                    }));
                }
            }

            @Override
            public void onFailure(Call<List<ETenderBid>> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                Toast.makeText(ETenderAdminDashboardActivity.this, "Failed to load data.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void createAward(ETenderBid bid) {
        ETenderAward award = new ETenderAward();
        award.setTenderId(bid.getTenderId());
        award.setBidId(bid.getId());
        award.setAwardedTo(bid.getCompanyName());
        award.setAwardedAmount(bid.getBidAmount());
        award.setAwardDate(new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(new java.util.Date()));

        ETenderRetrofitClient.getApiService().createAward(AdminSession.getToken(this), award).enqueue(new Callback<ETenderAward>() {
            @Override
            public void onResponse(Call<ETenderAward> call, Response<ETenderAward> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(ETenderAdminDashboardActivity.this, "Awarded successfully.", Toast.LENGTH_SHORT).show();
                    loadBids();
                } else {
                    Toast.makeText(ETenderAdminDashboardActivity.this, "Failed to award.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ETenderAward> call, Throwable t) {
                Toast.makeText(ETenderAdminDashboardActivity.this, "Server connection failed.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ── Awards ───────────────────────────────────────────────────────────────
    private void loadAwards() {
        swipeRefresh.setRefreshing(true);
        ETenderRetrofitClient.getApiService().getAllAwards(AdminSession.getToken(this)).enqueue(new Callback<List<ETenderAward>>() {
            @Override
            public void onResponse(Call<List<ETenderAward>> call, Response<List<ETenderAward>> response) {
                swipeRefresh.setRefreshing(false);
                List<ETenderAward> awards = response.isSuccessful() && response.body() != null
                        ? response.body() : new ArrayList<>();

                if (awards.isEmpty()) {
                    showEmpty("No awards given yet");
                } else {
                    showList();
                    rvList.setAdapter(new AdminAwardAdapter(awards, tenderTitleMap));
                }
            }

            @Override
            public void onFailure(Call<List<ETenderAward>> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                Toast.makeText(ETenderAdminDashboardActivity.this, "Failed to load data.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ── Helpers ──────────────────────────────────────────────────────────────
    private void loadNoticesForMap(Runnable onDone) {
        ETenderRetrofitClient.getApiService().getAllNotices().enqueue(new Callback<List<ETenderNotice>>() {
            @Override
            public void onResponse(Call<List<ETenderNotice>> call, Response<List<ETenderNotice>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    noticesCache = response.body();
                    updateTenderTitleMap(noticesCache);
                }
                onDone.run();
            }

            @Override
            public void onFailure(Call<List<ETenderNotice>> call, Throwable t) {
                onDone.run();
            }
        });
    }

    private void updateTenderTitleMap(List<ETenderNotice> notices) {
        tenderTitleMap.clear();
        for (ETenderNotice n : notices) {
            tenderTitleMap.put(n.getId(), n.getTitle());
        }
    }

    private void showEmpty(String message) {
        tvEmptyText.setText(message);
        layoutEmpty.setVisibility(View.VISIBLE);
        rvList.setVisibility(View.GONE);
    }

    private void showList() {
        layoutEmpty.setVisibility(View.GONE);
        rvList.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!AdminSession.isLoggedIn(this)) {
            finish();
            return;
        }
        // Refresh data every time we return here — e.g. after creating/editing
        // a notice in ETenderNoticeFormActivity, or approving a bid elsewhere.
        loadNoticesForMap(this::loadCurrentTab);
    }
}
