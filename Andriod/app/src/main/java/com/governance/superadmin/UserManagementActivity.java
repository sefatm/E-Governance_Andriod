package com.governance.superadmin;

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
import com.governance.superadmin.adapter.AppUserAdapter;
import com.governance.superadmin.api.UserAdminRetrofitClient;
import com.governance.superadmin.model.AppUserInfo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UserManagementActivity extends AppCompatActivity {

    // Valid backend role strings (app_user.role)
    private static final String[] ROLES = {
            "Super Admin", "Admin / Municipal Officer", "Department Officer",
            "Project Officer", "Health / Sanitation Officer", "Auditor / Accountant",
            "ElectionOfficer", "Citizen"
    };

    private RecyclerView rvList;
    private SwipeRefreshLayout swipeRefresh;
    private TextView tabPending, tabAll, tvEmptyText;
    private View layoutEmpty;

    private boolean showPendingOnly = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_management);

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

        swipeRefresh.setOnRefreshListener(this::loadUsers);

        loadUsers();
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
            tabPending.setBackgroundResource(R.drawable.bg_tab_selected_admin);
            tabPending.setTextColor(getResources().getColor(R.color.module_admin));
            tabPending.setTypeface(null, android.graphics.Typeface.BOLD);
            tabAll.setBackground(null);
            tabAll.setTextColor(getResources().getColor(R.color.text_secondary));
            tabAll.setTypeface(null, android.graphics.Typeface.NORMAL);
        } else {
            tabAll.setBackgroundResource(R.drawable.bg_tab_selected_admin);
            tabAll.setTextColor(getResources().getColor(R.color.module_admin));
            tabAll.setTypeface(null, android.graphics.Typeface.BOLD);
            tabPending.setBackground(null);
            tabPending.setTextColor(getResources().getColor(R.color.text_secondary));
            tabPending.setTypeface(null, android.graphics.Typeface.NORMAL);
        }

        loadUsers();
    }

    private void loadUsers() {
        swipeRefresh.setRefreshing(true);
        String token = AdminSession.getToken(this);

        Call<List<AppUserInfo>> call = showPendingOnly
                ? UserAdminRetrofitClient.getApiService().getPending(token)
                : UserAdminRetrofitClient.getApiService().getAll(token);

        call.enqueue(new Callback<List<AppUserInfo>>() {
            @Override
            public void onResponse(Call<List<AppUserInfo>> call, Response<List<AppUserInfo>> response) {
                swipeRefresh.setRefreshing(false);
                List<AppUserInfo> users = response.isSuccessful() && response.body() != null
                        ? response.body() : new ArrayList<>();

                if (users.isEmpty()) {
                    tvEmptyText.setText(showPendingOnly ? "No accounts waiting for approval" : "No users found");
                    layoutEmpty.setVisibility(View.VISIBLE);
                    rvList.setVisibility(View.GONE);
                } else {
                    layoutEmpty.setVisibility(View.GONE);
                    rvList.setVisibility(View.VISIBLE);
                    rvList.setAdapter(new AppUserAdapter(users, new AppUserAdapter.Listener() {
                        @Override
                        public void onApprove(AppUserInfo user) {
                            showRolePickerDialog("Approve Account",
                                    "Approve " + (user.getName() != null ? user.getName() : "this user") + ". Select their role:",
                                    user.getRole(),
                                    role -> approveUser(user.getId(), role));
                        }

                        @Override
                        public void onReject(AppUserInfo user) {
                            new AlertDialog.Builder(UserManagementActivity.this)
                                    .setTitle("Confirm Rejection")
                                    .setMessage("Do you want to reject application of " + (user.getName() != null ? user.getName() : "this user") + "?")
                                    .setPositiveButton("Reject", (dialog, which) -> rejectUser(user.getId()))
                                    .setNegativeButton("Cancel", null)
                                    .show();
                        }

                        @Override
                        public void onChangeRole(AppUserInfo user) {
                            showRolePickerDialog("Change Role",
                                    "Select new role for " + (user.getName() != null ? user.getName() : "this user") + ":",
                                    user.getRole(),
                                    role -> updateRole(user.getId(), role));
                        }

                        @Override
                        public void onToggleStatus(AppUserInfo user) {
                            String newStatus = "Active".equalsIgnoreCase(user.getStatus()) ? "Inactive" : "Active";
                            String msg = "Active".equals(newStatus)
                                    ? "Do you want to reactivate this account?"
                                    : "Do you want to deactivate this account? They will no longer be able to login.";
                            new AlertDialog.Builder(UserManagementActivity.this)
                                    .setTitle("Change Status")
                                    .setMessage(msg)
                                    .setPositiveButton("Confirm", (dialog, which) -> updateStatus(user.getId(), newStatus))
                                    .setNegativeButton("Cancel", null)
                                    .show();
                        }

                        @Override
                        public void onDelete(AppUserInfo user) {
                            new AlertDialog.Builder(UserManagementActivity.this)
                                    .setTitle("Confirm Delete")
                                    .setMessage("Are you sure you want to permanently delete account of " + (user.getName() != null ? user.getName() : "this user") + "?")
                                    .setPositiveButton("Delete", (dialog, which) -> deleteUser(user.getId()))
                                    .setNegativeButton("Cancel", null)
                                    .show();
                        }
                    }));
                }
            }

            @Override
            public void onFailure(Call<List<AppUserInfo>> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                Toast.makeText(UserManagementActivity.this, "Failed to load data.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private interface RoleSelectedListener {
        void onSelected(String role);
    }

    private void showRolePickerDialog(String title, String message, String currentRole, RoleSelectedListener listener) {
        int checkedIndex = 0;
        for (int i = 0; i < ROLES.length; i++) {
            if (ROLES[i].equalsIgnoreCase(currentRole)) {
                checkedIndex = i;
                break;
            }
        }

        final int[] selected = {checkedIndex};

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setSingleChoiceItems(ROLES, checkedIndex, (dialog, which) -> selected[0] = which)
                .setPositiveButton("Confirm", (dialog, which) -> listener.onSelected(ROLES[selected[0]]))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void approveUser(int id, String role) {
        Map<String, String> body = new HashMap<>();
        body.put("role", role);

        UserAdminRetrofitClient.getApiService().approve(AdminSession.getToken(this), id, body)
                .enqueue(simpleCallback("Approved successfully."));
    }

    private void rejectUser(int id) {
        UserAdminRetrofitClient.getApiService().reject(AdminSession.getToken(this), id)
                .enqueue(simpleCallback("Rejected successfully."));
    }

    private void updateRole(int id, String role) {
        Map<String, String> body = new HashMap<>();
        body.put("role", role);

        UserAdminRetrofitClient.getApiService().updateRole(AdminSession.getToken(this), id, body)
                .enqueue(simpleCallback("Role updated."));
    }

    private void updateStatus(int id, String status) {
        Map<String, String> body = new HashMap<>();
        body.put("status", status);

        UserAdminRetrofitClient.getApiService().updateStatus(AdminSession.getToken(this), id, body)
                .enqueue(simpleCallback("Status updated."));
    }

    private void deleteUser(int id) {
        UserAdminRetrofitClient.getApiService().delete(AdminSession.getToken(this), id)
                .enqueue(simpleCallback("Deleted successfully."));
    }

    private Callback<Map<String, Object>> simpleCallback(String successMessage) {
        return new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(UserManagementActivity.this, successMessage, Toast.LENGTH_SHORT).show();
                    loadUsers();
                } else {
                    String msg = "Action failed.";
                    if (response.errorBody() != null) {
                        try {
                            String err = response.errorBody().string();
                            if (err.contains("message")) {
                                msg = err.replaceAll(".*\"message\"\\s*:\\s*\"([^\"]*)\".*", "$1");
                            }
                        } catch (Exception ignored) { }
                    }
                    Toast.makeText(UserManagementActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(UserManagementActivity.this, "Server connection failed.", Toast.LENGTH_SHORT).show();
            }
        };
    }
}
