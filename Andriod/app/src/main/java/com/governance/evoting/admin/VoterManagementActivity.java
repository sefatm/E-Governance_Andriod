package com.governance.evoting.admin;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.governance.R;
import com.governance.api.RetrofitClient;
import com.governance.etender.api.AdminSession;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VoterManagementActivity extends AppCompatActivity {

    private RecyclerView rvVoters;
    private TextInputEditText etSearch;
    private ChipGroup chipGroup;
    private TextView tvEmptyState;

    private List<Map<String, Object>> allVoters = new ArrayList<>();
    private VoterAdapter adapter;
    private String activeFilter = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_voter_management);

        rvVoters   = findViewById(R.id.rvVoters);
        etSearch   = findViewById(R.id.etSearch);
        chipGroup  = findViewById(R.id.chipGroup);
        tvEmptyState = findViewById(R.id.tvEmptyState);

        rvVoters.setLayoutManager(new LinearLayoutManager(this));
        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) { applyFilter(); }
            @Override public void afterTextChanged(Editable s) {}
        });

        chipGroup.setOnCheckedStateChangeListener((group, ids) -> {
            if (ids.isEmpty()) return;
            int id = ids.get(0);
            if      (id == R.id.chipAll)      activeFilter = "All";
            else if (id == R.id.chipPending)  activeFilter = "PENDING";
            else if (id == R.id.chipApproved) activeFilter = "APPROVED";
            else if (id == R.id.chipRejected) activeFilter = "REJECTED";
            applyFilter();
        });

        loadVoters();
    }

    @Override
    protected void onResume() { super.onResume(); loadVoters(); }

    private void loadVoters() {
        String token = AdminSession.getToken(this);
        RetrofitClient.getApiService().getAllVoters(token)
                .enqueue(new Callback<List<Map<String, Object>>>() {
                    @Override
                    public void onResponse(Call<List<Map<String, Object>>> call,
                                           Response<List<Map<String, Object>>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            allVoters = response.body();
                            applyFilter();
                        }
                    }
                    @Override
                    public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {
                        Toast.makeText(VoterManagementActivity.this,
                                "Failed to load voter list.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void applyFilter() {
        String query = etSearch.getText() != null ? etSearch.getText().toString().toLowerCase() : "";
        List<Map<String, Object>> filtered = allVoters.stream().filter(v -> {
            String status = v.get("status") != null ? v.get("status").toString() : "";
            String name   = v.get("name")   != null ? v.get("name").toString().toLowerCase() : "";
            String nid    = v.get("nid")    != null ? v.get("nid").toString() : "";
            boolean matchFilter = activeFilter.equals("All") || status.equalsIgnoreCase(activeFilter);
            boolean matchSearch = query.isEmpty() || name.contains(query) || nid.contains(query);
            return matchFilter && matchSearch;
        }).collect(Collectors.toList());

        tvEmptyState.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);

        adapter = new VoterAdapter(filtered);
        rvVoters.setAdapter(adapter);
    }

    private void approveVoter(Map<String, Object> voter) {
        int id = ((Number) voter.get("id")).intValue();
        String token = AdminSession.getToken(this);
        RetrofitClient.getApiService().approveVoter(token, id)
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override
                    public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> r) {
                        Toast.makeText(VoterManagementActivity.this, "Voter approved.", Toast.LENGTH_SHORT).show();
                        loadVoters();
                    }
                    @Override
                    public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                        Toast.makeText(VoterManagementActivity.this, "Something went wrong.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void rejectVoter(Map<String, Object> voter) {
        int id = ((Number) voter.get("id")).intValue();
        String token = AdminSession.getToken(this);
        RetrofitClient.getApiService().rejectVoter(token, id)
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override
                    public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> r) {
                        Toast.makeText(VoterManagementActivity.this, "Voter rejected.", Toast.LENGTH_SHORT).show();
                        loadVoters();
                    }
                    @Override
                    public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                        Toast.makeText(VoterManagementActivity.this, "Something went wrong.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // ── Inner Adapter ──────────────────────────────────────────────────────
    private class VoterAdapter extends RecyclerView.Adapter<VoterAdapter.VH> {
        private final List<Map<String, Object>> items;

        VoterAdapter(List<Map<String, Object>> items) { this.items = items; }

        @Override
        public VH onCreateViewHolder(ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_voter_management, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(VH h, int pos) {
            Map<String, Object> voter = items.get(pos);
            h.tvName.setText(str(voter.get("name")));
            h.tvNid.setText("NID: " + str(voter.get("nid")));
            h.tvWard.setText(h.itemView.getContext().getString(R.string.ward_label, str(voter.get("ward"))));
            h.tvPhone.setText(str(voter.get("phone")));

            String status = str(voter.get("status"));
            h.tvStatus.setText(status);
            int color;
            if ("APPROVED".equalsIgnoreCase(status)) color = 0xFF1D9E75;
            else if ("REJECTED".equalsIgnoreCase(status)) color = 0xFFE24B4A;
            else color = 0xFFEF9F27;
            h.tvStatus.setTextColor(color);

            boolean isPending = "PENDING".equalsIgnoreCase(status);
            h.btnApprove.setVisibility(isPending ? View.VISIBLE : View.GONE);
            h.btnReject.setVisibility(isPending ? View.VISIBLE : View.GONE);

            h.btnApprove.setOnClickListener(v -> {
                new AlertDialog.Builder(VoterManagementActivity.this)
                        .setTitle("Approve Voter")
                        .setMessage("Do you want to approve " + str(voter.get("name")) + "?")
                        .setPositiveButton("Yes", (d, w) -> approveVoter(voter))
                        .setNegativeButton("No", null).show();
            });
            h.btnReject.setOnClickListener(v -> {
                new AlertDialog.Builder(VoterManagementActivity.this)
                        .setTitle("Reject Voter")
                        .setMessage("Do you want to reject " + str(voter.get("name")) + "?")
                        .setPositiveButton("Yes", (d, w) -> rejectVoter(voter))
                        .setNegativeButton("No", null).show();
            });
        }

        @Override public int getItemCount() { return items.size(); }

        class VH extends RecyclerView.ViewHolder {
            TextView tvName, tvNid, tvWard, tvPhone, tvStatus;
            android.widget.Button btnApprove, btnReject;
            VH(View v) {
                super(v);
                tvName    = v.findViewById(R.id.tvName);
                tvNid     = v.findViewById(R.id.tvNid);
                tvWard    = v.findViewById(R.id.tvWard);
                tvPhone   = v.findViewById(R.id.tvPhone);
                tvStatus  = v.findViewById(R.id.tvStatus);
                btnApprove = v.findViewById(R.id.btnApprove);
                btnReject  = v.findViewById(R.id.btnReject);
            }
        }
    }

    private String str(Object o) { return o != null ? o.toString() : "-"; }
}
