package com.governance.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.governance.R;
import com.governance.adapter.ElectionAdapter;
import com.governance.api.RetrofitClient;
import com.governance.model.Election;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ElectionListActivity extends AppCompatActivity {

    private RecyclerView       rvElections;
    private ElectionAdapter    adapter;
    private TextInputEditText  etSearch;
    private ChipGroup          chipGroup;
    private TextView           tvActiveElections;

    private List<Election> allElections = new ArrayList<>();
    private String         activeFilter = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_election_list);

        rvElections = findViewById(R.id.rvElections);
        etSearch    = findViewById(R.id.etSearch);
        chipGroup   = findViewById(R.id.chipGroup);
        tvActiveElections = findViewById(R.id.tvActiveElections);

        rvElections.setLayoutManager(new LinearLayoutManager(this));

        // Back button
        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        // Election Commission branding — downsized via Glide (the source PNG is 1280x1280)
        ImageView ivEcLogo = findViewById(R.id.ivEcLogo);
        if (ivEcLogo != null) {
            Glide.with(this).load(R.drawable.election_commission).override(120, 120).into(ivEcLogo);
        }
        ImageView ivEcWatermark = findViewById(R.id.ivEcWatermark);
        if (ivEcWatermark != null) {
            Glide.with(this).load(R.drawable.election_commission).override(240, 240).into(ivEcWatermark);
        }

        findViewById(R.id.cardVoterApply).setOnClickListener(v ->
                startActivity(new Intent(this, VoterApplyActivity.class)));

        loadElections();

        // Search
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) { applyFilter(); }
            @Override public void afterTextChanged(Editable s) {}
        });

        // Chip filter
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if      (id == R.id.chipAll)       activeFilter = "All";
            else if (id == R.id.chipActive)    activeFilter = "ACTIVE";
            else if (id == R.id.chipUpcoming)  activeFilter = "UPCOMING";
            else if (id == R.id.chipCompleted) activeFilter = "COMPLETED";
            applyFilter();
        });
    }

    private void loadElections() {
        String token = com.governance.etender.api.AdminSession.getToken(this);
        RetrofitClient.getApiService().getAllElections(token).enqueue(new Callback<List<Election>>() {
            @Override
            public void onResponse(Call<List<Election>> call, Response<List<Election>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    allElections = response.body();
                    
                    long activeCount = allElections.stream()
                        .filter(e -> "ACTIVE".equalsIgnoreCase(e.getStatus())).count();
                    if (tvActiveElections != null) {
                        tvActiveElections.setText(String.valueOf(activeCount));
                    }

                    applyFilter();
                }
            }
            @Override
            public void onFailure(Call<List<Election>> call, Throwable t) {
                Toast.makeText(ElectionListActivity.this,
                    "Elections load করতে সমস্যা হয়েছে।", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void applyFilter() {
        String query = etSearch.getText() != null ? etSearch.getText().toString().toLowerCase() : "";

        List<Election> filtered = allElections.stream().filter(e -> {
            boolean matchStatus = activeFilter.equals("All")
                || (e.getStatus() != null && e.getStatus().toUpperCase().equals(activeFilter));
            boolean matchSearch = query.isEmpty()
                || e.getName().toLowerCase().contains(query)
                || (e.getType() != null && e.getType().toLowerCase().contains(query));
            return matchStatus && matchSearch;
        }).collect(Collectors.toList());

        adapter = new ElectionAdapter(filtered, new ElectionAdapter.OnElectionClick() {
            @Override
            public void onVoteClick(Election election) {
                SharedPreferences prefs = getSharedPreferences("evoting_prefs", MODE_PRIVATE);
                boolean alreadyVerified = prefs.getInt("voter_reg_id", 0) > 0;

                Intent intent = new Intent(ElectionListActivity.this,
                        alreadyVerified ? CandidateActivity.class : VoterVerifyActivity.class);
                intent.putExtra("election_id",   election.getId());
                intent.putExtra("election_name", election.getName());
                intent.putExtra("election_type", election.getType());
                startActivity(intent);
            }

            @Override
            public void onNomineeClick(Election election) {
                Intent intent = new Intent(ElectionListActivity.this, NomineeApplyActivity.class);
                intent.putExtra("election_id", election.getId());
                intent.putExtra("election_type", election.getType());
                startActivity(intent);
            }

            @Override
            public void onResultClick(Election election) {
                Intent intent = new Intent(ElectionListActivity.this, ResultActivity.class);
                intent.putExtra("election_id", election.getId());
                startActivity(intent);
            }
        });
        rvElections.setAdapter(adapter);
    }
}
