package com.governance.superadmin;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.governance.R;
import com.governance.api.RetrofitClient;
import com.governance.etender.api.AdminSession;
import com.governance.etender.api.ETenderRetrofitClient;
import com.governance.etender.model.ETenderBid;
import com.governance.familycard.api.FamilyCardRetrofitClient;
import com.governance.familycard.model.FamilyCard;
import com.governance.health.api.HealthRetrofitClient;
import com.governance.health.model.EpiChild;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Super Admin only — aggregates citizen applications from all 5 modules
 * in a single filterable list. Uses traditional loops (no Stream API)
 * for full API 24 compatibility without desugaring.
 */
public class AllApplicationsActivity extends AppCompatActivity {

    private RecyclerView rvApplications;
    private ChipGroup chipGroup;
    private TextInputEditText etSearch;
    private TextView tvEmptyState, tvCount;

    private final List<AppEntry> allEntries = new ArrayList<>();
    private String activeFilter = "All";
    private int pendingLoads = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_applications);

        rvApplications = findViewById(R.id.rvApplications);
        chipGroup       = findViewById(R.id.chipGroup);
        etSearch        = findViewById(R.id.etSearch);
        tvEmptyState    = findViewById(R.id.tvEmptyState);
        tvCount         = findViewById(R.id.tvCount);

        rvApplications.setLayoutManager(new LinearLayoutManager(this));
        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) { applyFilter(); }
            @Override public void afterTextChanged(Editable s) {}
        });

        chipGroup.setOnCheckedStateChangeListener((group, ids) -> {
            if (ids.isEmpty()) return;
            int id = ids.get(0);
            if      (id == R.id.chipAll)        activeFilter = "All";
            else if (id == R.id.chipVoter)      activeFilter = "Voter Application";
            else if (id == R.id.chipNominee)    activeFilter = "Nominee Application";
            else if (id == R.id.chipFamilyCard) activeFilter = "Family Card";
            else if (id == R.id.chipEpi)        activeFilter = "EPI Registration";
            else if (id == R.id.chipTender)     activeFilter = "Tender Bid";
            applyFilter();
        });

        loadAll();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAll();
    }

    private void loadAll() {
        allEntries.clear();
        pendingLoads = 5;
        loadVoterApplications();
        loadNomineeApplications();
        loadFamilyCardApplications();
        loadEpiRegistrations();
        loadTenderBids();
    }

    private synchronized void onOneLoadFinished() {
        pendingLoads--;
        if (pendingLoads <= 0) {
            runOnUiThread(this::applyFilter);
        }
    }

    // ── Voter Apply ───────────────────────────────────────────────────────
    private void loadVoterApplications() {
        String token = AdminSession.getToken(this);
        RetrofitClient.getApiService().getAllVoters(token)
                .enqueue(new Callback<List<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<List<Map<String, Object>>> call,
                                   Response<List<Map<String, Object>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    for (Map<String, Object> v : response.body()) {
                        allEntries.add(new AppEntry(
                                "Voter Application",
                                str(v.get("name")),
                                "NID: " + str(v.get("nid")) + " · " + str(v.get("electionType")),
                                str(v.get("status")),
                                str(v.get("createdAt"))
                        ));
                    }
                }
                onOneLoadFinished();
            }
            @Override
            public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {
                onOneLoadFinished();
            }
        });
    }

    // ── Nominee Apply ─────────────────────────────────────────────────────
    private void loadNomineeApplications() {
        String token = AdminSession.getToken(this);
        RetrofitClient.getApiService().getAllNomineesRaw(token)
                .enqueue(new Callback<List<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<List<Map<String, Object>>> call,
                                   Response<List<Map<String, Object>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    for (Map<String, Object> n : response.body()) {
                        String party = n.get("party") != null ? " · " + str(n.get("party")) : "";
                        allEntries.add(new AppEntry(
                                "Nominee Application",
                                str(n.get("name")),
                                "NID: " + str(n.get("nid")) + " · " + str(n.get("electionType")) + party,
                                str(n.get("status")),
                                str(n.get("createdAt"))
                        ));
                    }
                }
                onOneLoadFinished();
            }
            @Override
            public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {
                onOneLoadFinished();
            }
        });
    }

    // ── Family Card Apply ─────────────────────────────────────────────────
    private void loadFamilyCardApplications() {
        String token = AdminSession.getToken(this);
        FamilyCardRetrofitClient.getApiService().getAll(token)
                .enqueue(new Callback<List<FamilyCard>>() {
            @Override
            public void onResponse(Call<List<FamilyCard>> call, Response<List<FamilyCard>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    for (FamilyCard c : response.body()) {
                        allEntries.add(new AppEntry(
                                "Family Card",
                                safe(c.getHolderName()),
                                "Card: " + safe(c.getCardNo()) + " · Ward: " + safe(c.getWard()),
                                safe(c.getStatus()),
                                safe(c.getCreatedAt())
                        ));
                    }
                }
                onOneLoadFinished();
            }
            @Override
            public void onFailure(Call<List<FamilyCard>> call, Throwable t) {
                onOneLoadFinished();
            }
        });
    }

    // ── EPI Register ──────────────────────────────────────────────────────
    private void loadEpiRegistrations() {
        String token = AdminSession.getToken(this);
        HealthRetrofitClient.getApiService().getAllChildren(token)
                .enqueue(new Callback<List<EpiChild>>() {
            @Override
            public void onResponse(Call<List<EpiChild>> call, Response<List<EpiChild>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    for (EpiChild c : response.body()) {
                        allEntries.add(new AppEntry(
                                "EPI Registration",
                                safe(c.getChildName()),
                                "Phone: " + safe(c.getGuardianPhone()) + " · Card: " + safe(c.getCardNo()),
                                safe(c.getStatus()),
                                safe(c.getCreatedAt())
                        ));
                    }
                }
                onOneLoadFinished();
            }
            @Override
            public void onFailure(Call<List<EpiChild>> call, Throwable t) {
                onOneLoadFinished();
            }
        });
    }

    // ── ETender Bid ───────────────────────────────────────────────────────
    private void loadTenderBids() {
        String token = AdminSession.getToken(this);
        ETenderRetrofitClient.getApiService().getAllBids(token)
                .enqueue(new Callback<List<ETenderBid>>() {
            @Override
            public void onResponse(Call<List<ETenderBid>> call, Response<List<ETenderBid>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    for (ETenderBid b : response.body()) {
                        String amount = b.getBidAmount() != null
                                ? String.valueOf(b.getBidAmount().longValue()) : "0";
                        allEntries.add(new AppEntry(
                                "Tender Bid",
                                safe(b.getBidderName()),
                                safe(b.getCompanyName()) + " · ৳ " + amount,
                                safe(b.getStatus()),
                                safe(b.getSubmittedAt())
                        ));
                    }
                }
                onOneLoadFinished();
            }
            @Override
            public void onFailure(Call<List<ETenderBid>> call, Throwable t) {
                onOneLoadFinished();
            }
        });
    }

    // ── Filter + render (traditional loops, no Stream API) ────────────────
    private void applyFilter() {
        String query = etSearch.getText() != null
                ? etSearch.getText().toString().toLowerCase().trim() : "";

        final List<AppEntry> filtered = new ArrayList<>();
        for (AppEntry e : allEntries) {
            boolean matchType   = activeFilter.equals("All") || activeFilter.equals(e.type);
            boolean matchSearch = query.isEmpty()
                    || e.name.toLowerCase().contains(query)
                    || e.subtitle.toLowerCase().contains(query);
            if (matchType && matchSearch) filtered.add(e);
        }

        // Sort newest first (ISO date strings compare lexicographically correctly)
        Collections.sort(filtered, new Comparator<AppEntry>() {
            @Override public int compare(AppEntry a, AppEntry b) {
                return b.createdAt.compareTo(a.createdAt);
            }
        });

        tvCount.setText("Total " + filtered.size() + " Applications");
        tvEmptyState.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
        rvApplications.setVisibility(filtered.isEmpty() ? View.GONE : View.VISIBLE);
        rvApplications.setAdapter(new AppEntryAdapter(filtered));
    }

    // ── Data holder ───────────────────────────────────────────────────────
    static class AppEntry {
        final String type, name, subtitle, status, createdAt;
        AppEntry(String type, String name, String subtitle, String status, String createdAt) {
            this.type      = type;
            this.name      = name      != null ? name      : "-";
            this.subtitle  = subtitle  != null ? subtitle  : "";
            this.status    = (status   != null && !status.isEmpty()) ? status : "PENDING";
            this.createdAt = createdAt != null ? createdAt : "";
        }
    }

    // ── Adapter ───────────────────────────────────────────────────────────
    static class AppEntryAdapter extends RecyclerView.Adapter<AppEntryAdapter.VH> {
        private final List<AppEntry> items;
        AppEntryAdapter(List<AppEntry> items) { this.items = items; }

        @Override
        public VH onCreateViewHolder(ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_application_entry, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(VH h, int pos) {
            AppEntry e = items.get(pos);
            h.tvName.setText(e.name);
            h.tvSubtitle.setText(e.subtitle);
            h.tvType.setText(e.type);
            h.tvDate.setText(formatDate(e.createdAt));
            h.tvStatus.setText(e.status);

            String su = e.status.toUpperCase();
            int color;
            if      (su.contains("APPROV") || su.contains("AWARD")) color = 0xFF1D9E75;
            else if (su.contains("REJECT"))                          color = 0xFFE24B4A;
            else                                                      color = 0xFFEF9F27;
            h.tvStatus.setTextColor(color);
        }

        private String formatDate(String raw) {
            if (raw == null || raw.isEmpty()) return "-";
            int t = raw.indexOf('T');
            return t > 0 ? raw.substring(0, t) : raw;
        }

        @Override public int getItemCount() { return items.size(); }

        static class VH extends RecyclerView.ViewHolder {
            TextView tvName, tvSubtitle, tvType, tvStatus, tvDate;
            VH(View v) {
                super(v);
                tvName     = v.findViewById(R.id.tvName);
                tvSubtitle = v.findViewById(R.id.tvSubtitle);
                tvType     = v.findViewById(R.id.tvType);
                tvStatus   = v.findViewById(R.id.tvStatus);
                tvDate     = v.findViewById(R.id.tvDate);
            }
        }
    }

    private String str(Object o)  { return o != null ? o.toString() : "-"; }
    private String safe(String s) { return s != null ? s : "-"; }
}
