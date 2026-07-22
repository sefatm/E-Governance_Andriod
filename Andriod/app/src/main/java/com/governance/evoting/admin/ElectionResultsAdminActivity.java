package com.governance.evoting.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.governance.R;
import com.governance.etender.api.AdminSession;
import com.governance.evoting.admin.api.ElectionAdminRetrofitClient;
import com.governance.evoting.admin.model.AdminElection;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ElectionResultsAdminActivity extends AppCompatActivity {

    private Spinner      spinnerElection;
    private RecyclerView rvResults;
    private TextView     tvEmpty, tvTotalVotes;
    private View         cardStats;

    private final List<AdminElection> elections = new ArrayList<>();
    private int preselectedId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_election_results_admin);

        spinnerElection = findViewById(R.id.spinnerElection);
        rvResults       = findViewById(R.id.rvResults);
        tvEmpty         = findViewById(R.id.tvEmpty);
        tvTotalVotes    = findViewById(R.id.tvTotalVotes);
        cardStats       = findViewById(R.id.cardStats);

        rvResults.setLayoutManager(new LinearLayoutManager(this));

        preselectedId = getIntent().getIntExtra("election_id", -1);

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        loadElections();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!AdminSession.isLoggedIn(this)) finish();
    }

    private void loadElections() {
        ElectionAdminRetrofitClient.getApiService()
                .getAllElections(AdminSession.getToken(this))
                .enqueue(new Callback<List<AdminElection>>() {
                    @Override
                    public void onResponse(Call<List<AdminElection>> call,
                                           Response<List<AdminElection>> response) {
                        if (response.isSuccessful() && response.body() != null
                                && !response.body().isEmpty()) {
                            elections.clear();
                            elections.addAll(response.body());

                            List<String> names = new ArrayList<>();
                            int preselectedPos = 0;
                            for (int i = 0; i < elections.size(); i++) {
                                names.add(elections.get(i).getName());
                                if (elections.get(i).getId() == preselectedId)
                                    preselectedPos = i;
                            }

                            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                                    ElectionResultsAdminActivity.this,
                                    android.R.layout.simple_spinner_item, names);
                            adapter.setDropDownViewResource(
                                    android.R.layout.simple_spinner_dropdown_item);
                            spinnerElection.setAdapter(adapter);
                            spinnerElection.setSelection(preselectedPos);

                            spinnerElection.setOnItemSelectedListener(
                                    new AdapterView.OnItemSelectedListener() {
                                        @Override
                                        public void onItemSelected(AdapterView<?> parent,
                                                                   View view, int position, long id) {
                                            loadResults(elections.get(position).getId());
                                        }
                                        @Override
                                        public void onNothingSelected(AdapterView<?> parent) {}
                                    });

                            loadResults(elections.get(preselectedPos).getId());
                        } else {
                            Toast.makeText(ElectionResultsAdminActivity.this,
                                    "No elections found.", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<AdminElection>> call, Throwable t) {
                        Toast.makeText(ElectionResultsAdminActivity.this,
                                "Failed to load.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void loadResults(int electionId) {
        tvEmpty.setVisibility(View.GONE);
        cardStats.setVisibility(View.GONE);
        rvResults.setAdapter(null);

        ElectionAdminRetrofitClient.getApiService()
                .getResult(AdminSession.getToken(this), electionId)
                .enqueue(new Callback<List<Map<String, Object>>>() {
                    @Override
                    public void onResponse(Call<List<Map<String, Object>>> call,
                                           Response<List<Map<String, Object>>> response) {

                        List<Map<String, Object>> results =
                                response.isSuccessful() && response.body() != null
                                        ? response.body() : new ArrayList<>();

                        if (results.isEmpty()) {
                            tvEmpty.setVisibility(View.VISIBLE);
                            cardStats.setVisibility(View.GONE);
                        } else {
                            tvEmpty.setVisibility(View.GONE);
                            cardStats.setVisibility(View.VISIBLE);

                            // FIX: Backend "votes" key — আগে "voteCount" লেখা ছিল
                            int totalVotes = 0;
                            for (Map<String, Object> r : results) {
                                // "votes" key try first, fallback to "voteCount"
                                Object v = r.containsKey("votes") ? r.get("votes")
                                         : r.get("voteCount");
                                if (v != null) totalVotes += ((Number) v).intValue();
                            }
                            tvTotalVotes.setText("Total Votes: " + totalVotes);

                            rvResults.setAdapter(
                                    new com.governance.evoting.admin.adapter.ResultAdapter(results));
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {
                        Toast.makeText(ElectionResultsAdminActivity.this,
                                "Failed to load results.", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
