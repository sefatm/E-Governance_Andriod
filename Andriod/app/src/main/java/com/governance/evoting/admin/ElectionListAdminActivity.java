package com.governance.evoting.admin;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.governance.R;
import com.governance.etender.api.AdminSession;
import com.governance.evoting.admin.adapter.AdminElectionAdapter;
import com.governance.evoting.admin.api.ElectionAdminRetrofitClient;
import com.governance.evoting.admin.model.AdminElection;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ElectionListAdminActivity extends AppCompatActivity {

    private RecyclerView rvList;
    private SwipeRefreshLayout swipeRefresh;
    private View layoutEmpty;
    private FloatingActionButton fabAdd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_election_list_admin);

        rvList       = findViewById(R.id.rvList);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        layoutEmpty  = findViewById(R.id.layoutEmpty);
        fabAdd       = findViewById(R.id.fabAdd);

        rvList.setLayoutManager(new LinearLayoutManager(this));

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());
        fabAdd.setOnClickListener(v -> showElectionForm(null));
        swipeRefresh.setOnRefreshListener(this::loadElections);

        loadElections();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!AdminSession.isLoggedIn(this)) finish();
    }

    private void loadElections() {
        swipeRefresh.setRefreshing(true);
        ElectionAdminRetrofitClient.getApiService().getAllElections(AdminSession.getToken(this))
                .enqueue(new Callback<List<AdminElection>>() {
                    @Override
                    public void onResponse(Call<List<AdminElection>> call, Response<List<AdminElection>> response) {
                        swipeRefresh.setRefreshing(false);
                        List<AdminElection> elections = response.isSuccessful() && response.body() != null
                                ? response.body() : new ArrayList<>();
                        if (elections.isEmpty()) {
                            layoutEmpty.setVisibility(View.VISIBLE);
                            rvList.setVisibility(View.GONE);
                        } else {
                            layoutEmpty.setVisibility(View.GONE);
                            rvList.setVisibility(View.VISIBLE);
                            rvList.setAdapter(new AdminElectionAdapter(elections, new AdminElectionAdapter.Listener() {
                                @Override
                                public void onStatusChange(AdminElection e) {
                                    String next = "ACTIVE".equalsIgnoreCase(e.getStatus()) ? "COMPLETED" : "ACTIVE";
                                    changeStatus(e.getId(), next);
                                }
                                @Override
                                public void onResults(AdminElection e) {
                                    Intent intent = new Intent(ElectionListAdminActivity.this, ElectionResultsAdminActivity.class);
                                    intent.putExtra("election_id", e.getId());
                                    intent.putExtra("election_name", e.getName());
                                    startActivity(intent);
                                }
                                @Override
                                public void onDelete(AdminElection e) {
                                    new AlertDialog.Builder(ElectionListAdminActivity.this)
                                            .setTitle("Delete Election")
                                            .setMessage("Do you want to delete \"" + e.getName() + "\"?")
                                            .setPositiveButton("Delete", (d, w) -> deleteElection(e.getId()))
                                            .setNegativeButton("Cancel", null)
                                            .show();
                                }
                            }));
                        }
                    }
                    @Override
                    public void onFailure(Call<List<AdminElection>> call, Throwable t) {
                        swipeRefresh.setRefreshing(false);
                        Toast.makeText(ElectionListAdminActivity.this, "Failed to load.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showElectionForm(AdminElection existing) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_election_form, null);
        TextInputEditText etName  = view.findViewById(R.id.etElectionName);
        TextInputEditText etType  = view.findViewById(R.id.etElectionType);
        TextInputEditText etArea  = view.findViewById(R.id.etElectionArea);
        TextInputEditText etStart = view.findViewById(R.id.etStartDate);
        TextInputEditText etEnd   = view.findViewById(R.id.etEndDate);
        TextInputEditText etDesc  = view.findViewById(R.id.etDescription);

        etStart.setOnClickListener(v -> showDatePicker(etStart));
        etEnd.setOnClickListener(v -> showDatePicker(etEnd));

        if (existing != null) {
            etName.setText(existing.getName());
            etType.setText(existing.getType());
            etArea.setText(existing.getArea());
            etStart.setText(existing.getStartDate());
            etEnd.setText(existing.getEndDate());
            etDesc.setText(existing.getDescription());
        }

        new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Create New Election" : "Edit Election")
                .setView(view)
                .setPositiveButton("Save", (dialog, which) -> {
                    String name = text(etName);
                    String type = text(etType);
                    if (name.isEmpty() || type.isEmpty()) {
                        Toast.makeText(this, "Name and Type are required.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    AdminElection e = new AdminElection();
                    e.setName(name);
                    e.setType(type);
                    e.setArea(text(etArea));
                    e.setStartDate(text(etStart));
                    e.setEndDate(text(etEnd));
                    e.setDescription(text(etDesc));
                    createElection(e);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showDatePicker(TextInputEditText et) {
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, y, m, d) ->
                et.setText(String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)),
                c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void createElection(AdminElection e) {
        ElectionAdminRetrofitClient.getApiService().createElection(AdminSession.getToken(this), e)
                .enqueue(new Callback<AdminElection>() {
                    @Override
                    public void onResponse(Call<AdminElection> call, Response<AdminElection> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(ElectionListAdminActivity.this, "Election created.", Toast.LENGTH_SHORT).show();
                            loadElections();
                        } else {
                            Toast.makeText(ElectionListAdminActivity.this, "Failed to create.", Toast.LENGTH_SHORT).show();
                        }
                    }
                    @Override
                    public void onFailure(Call<AdminElection> call, Throwable t) {
                        Toast.makeText(ElectionListAdminActivity.this, "Server এর সাথে সংযোগ ব্যর্থ হয়েছে।", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void changeStatus(int id, String status) {
        Map<String, String> body = new HashMap<>();
        body.put("status", status);
        ElectionAdminRetrofitClient.getApiService().updateElectionStatus(AdminSession.getToken(this), id, body)
                .enqueue(new Callback<AdminElection>() {
                    @Override
                    public void onResponse(Call<AdminElection> call, Response<AdminElection> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(ElectionListAdminActivity.this, "Status updated.", Toast.LENGTH_SHORT).show();
                            loadElections();
                        } else {
                            Toast.makeText(ElectionListAdminActivity.this, "Failed to update status.", Toast.LENGTH_SHORT).show();
                        }
                    }
                    @Override
                    public void onFailure(Call<AdminElection> call, Throwable t) {
                        Toast.makeText(ElectionListAdminActivity.this, "Server connection failed.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void deleteElection(int id) {
        ElectionAdminRetrofitClient.getApiService().deleteElection(AdminSession.getToken(this), id)
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override
                    public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                        Toast.makeText(ElectionListAdminActivity.this, response.isSuccessful() ? "Deleted successfully." : "Deletion failed.", Toast.LENGTH_SHORT).show();
                        if (response.isSuccessful()) loadElections();
                    }
                    @Override
                    public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                        Toast.makeText(ElectionListAdminActivity.this, "Server connection failed.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private String text(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}
