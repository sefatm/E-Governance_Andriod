package com.governance.evoting.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.governance.R;
import com.governance.etender.api.AdminSession;
import com.governance.evoting.admin.adapter.AdminNomineeAdapter;
import com.governance.evoting.admin.api.ElectionAdminRetrofitClient;
import com.governance.evoting.admin.model.AdminNominee;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NomineeApprovalActivity extends AppCompatActivity {

    private RecyclerView rvList;
    private SwipeRefreshLayout swipeRefresh;
    private View layoutEmpty;
    private TextView tabPending, tabApproved, tabAll;

    private String currentFilter = "PENDING";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nominee_approval);

        rvList       = findViewById(R.id.rvList);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        layoutEmpty  = findViewById(R.id.layoutEmpty);
        tabPending   = findViewById(R.id.tabPending);
        tabApproved  = findViewById(R.id.tabApproved);
        tabAll       = findViewById(R.id.tabAll);

        rvList.setLayoutManager(new LinearLayoutManager(this));
        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        tabPending.setOnClickListener(v -> selectTab("PENDING"));
        tabApproved.setOnClickListener(v -> selectTab("APPROVED"));
        tabAll.setOnClickListener(v -> selectTab("ALL"));

        swipeRefresh.setOnRefreshListener(this::loadNominees);
        loadNominees();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!AdminSession.isLoggedIn(this)) finish();
    }

    private void selectTab(String filter) {
        currentFilter = filter;
        resetTab(tabPending);
        resetTab(tabApproved);
        resetTab(tabAll);
        TextView selected = "PENDING".equals(filter) ? tabPending : "APPROVED".equals(filter) ? tabApproved : tabAll;
        selected.setBackgroundResource(R.drawable.bg_tab_selected);
        selected.setTextColor(getResources().getColor(R.color.accent_primary));
        selected.setTypeface(null, android.graphics.Typeface.BOLD);
        loadNominees();
    }

    private void resetTab(TextView tv) {
        tv.setBackground(null);
        tv.setTextColor(getResources().getColor(R.color.text_secondary));
        tv.setTypeface(null, android.graphics.Typeface.NORMAL);
    }

    private void loadNominees() {
        swipeRefresh.setRefreshing(true);
        ElectionAdminRetrofitClient.getApiService().getAllNominees(AdminSession.getToken(this))
                .enqueue(new Callback<List<AdminNominee>>() {
                    @Override
                    public void onResponse(Call<List<AdminNominee>> call, Response<List<AdminNominee>> response) {
                        swipeRefresh.setRefreshing(false);
                        List<AdminNominee> all = response.isSuccessful() && response.body() != null
                                ? response.body() : new ArrayList<>();

                        List<AdminNominee> filtered = new ArrayList<>();
                        for (AdminNominee n : all) {
                            String s = n.getStatus() != null ? n.getStatus().toUpperCase() : "PENDING";
                            if ("ALL".equals(currentFilter) || s.equals(currentFilter)) filtered.add(n);
                        }

                        if (filtered.isEmpty()) {
                            layoutEmpty.setVisibility(View.VISIBLE);
                            rvList.setVisibility(View.GONE);
                        } else {
                            layoutEmpty.setVisibility(View.GONE);
                            rvList.setVisibility(View.VISIBLE);
                            rvList.setAdapter(new AdminNomineeAdapter(filtered, new AdminNomineeAdapter.Listener() {
                                @Override
                                public void onApprove(AdminNominee n) {
                                    new AlertDialog.Builder(NomineeApprovalActivity.this)
                                            .setTitle("Approve Nominee")
                                            .setMessage("Do you want to approve " + n.getName() + "?")
                                            .setPositiveButton("Approve", (d, w) -> approveNominee(n.getId()))
                                            .setNegativeButton("Cancel", null)
                                            .show();
                                }
                                @Override
                                public void onReject(AdminNominee n) {
                                    showRejectDialog(n);
                                }
                                @Override
                                public void onDelete(AdminNominee n) {
                                    new AlertDialog.Builder(NomineeApprovalActivity.this)
                                            .setTitle("Delete Nominee")
                                            .setMessage("Do you want to delete " + n.getName() + "?")
                                            .setPositiveButton("Delete", (d, w) -> deleteNominee(n.getId()))
                                            .setNegativeButton("Cancel", null)
                                            .show();
                                }
                            }));
                        }
                    }
                    @Override
                    public void onFailure(Call<List<AdminNominee>> call, Throwable t) {
                        swipeRefresh.setRefreshing(false);
                        Toast.makeText(NomineeApprovalActivity.this, "Failed to load.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showRejectDialog(AdminNominee n) {
        EditText input = new EditText(this);
        input.setHint("Enter reason for rejection");
        input.setPadding(40, 24, 40, 24);
        new AlertDialog.Builder(this)
                .setTitle("Reject Nominee")
                .setView(input)
                .setPositiveButton("Reject", (d, w) -> {
                    String reason = input.getText() != null ? input.getText().toString().trim() : "No reason provided";
                    Map<String, String> body = new HashMap<>();
                    body.put("reason", reason);
                    ElectionAdminRetrofitClient.getApiService().rejectNominee(AdminSession.getToken(this), n.getId(), body)
                            .enqueue(simpleCallback("Rejected successfully."));
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void approveNominee(int id) {
        ElectionAdminRetrofitClient.getApiService().approveNominee(AdminSession.getToken(this), id)
                .enqueue(new Callback<Object>() {
                    @Override
                    public void onResponse(Call<Object> call, Response<Object> response) {
                        Toast.makeText(NomineeApprovalActivity.this, response.isSuccessful() ? "Approved." : "Failed to approve.", Toast.LENGTH_SHORT).show();
                        if (response.isSuccessful()) loadNominees();
                    }
                    @Override
                    public void onFailure(Call<Object> call, Throwable t) {
                        Toast.makeText(NomineeApprovalActivity.this, "Server connection failed.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void deleteNominee(int id) {
        ElectionAdminRetrofitClient.getApiService().deleteNominee(AdminSession.getToken(this), id)
                .enqueue(simpleCallback("Deleted successfully."));
    }

    private Callback<Object> simpleCallback(String msg) {
        return new Callback<Object>() {
            @Override
            public void onResponse(Call<Object> call, Response<Object> response) {
                Toast.makeText(NomineeApprovalActivity.this, response.isSuccessful() ? msg : "Failed.", Toast.LENGTH_SHORT).show();
                if (response.isSuccessful()) loadNominees();
            }
            @Override
            public void onFailure(Call<Object> call, Throwable t) {
                Toast.makeText(NomineeApprovalActivity.this, "Server connection failed.", Toast.LENGTH_SHORT).show();
            }
        };
    }
}
