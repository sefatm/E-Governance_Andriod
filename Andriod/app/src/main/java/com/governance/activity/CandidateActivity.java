package com.governance.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.governance.R;
import com.governance.adapter.CandidateAdapter;
import com.governance.api.RetrofitClient;
import com.governance.model.Nominee;
import com.google.android.material.button.MaterialButton;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CandidateActivity extends AppCompatActivity {

    private RecyclerView rvCandidates;
    private MaterialButton btnProceed;
    private TextView tvElectionInfo;
    private CandidateAdapter adapter;
    private int electionId;
    private int voterRegId;
    private String electionName, electionType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_candidates);

        electionId   = getIntent().getIntExtra("election_id", 0);
        electionName = getIntent().getStringExtra("election_name");
        electionType = getIntent().getStringExtra("election_type");

        rvCandidates  = findViewById(R.id.rvCandidates);
        btnProceed    = findViewById(R.id.btnProceed);
        tvElectionInfo= findViewById(R.id.tvElectionInfo);

        tvElectionInfo.setText(electionName + " · Choose 1 candidate");

        // 2-column grid
        rvCandidates.setLayoutManager(new GridLayoutManager(this, 2));

        android.content.SharedPreferences prefs = getSharedPreferences("evoting_prefs", MODE_PRIVATE);
        voterRegId = prefs.getInt("voter_reg_id", 0);

        if (voterRegId == 0) {
            Toast.makeText(this, "Voter not verified. Please try again.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        checkHasVoted();
        loadCandidates();

        btnProceed.setOnClickListener(v -> {
            Nominee selected = adapter.getSelectedCandidate();
            if (selected == null) {
                Toast.makeText(this, "Please select a candidate.", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(this, VoteConfirmActivity.class);
            intent.putExtra("election_id",    electionId);
            intent.putExtra("election_name",  electionName);
            intent.putExtra("candidate_id",   selected.getId());
            intent.putExtra("candidate_name", selected.getName());
            intent.putExtra("candidate_party",selected.getParty());
            intent.putExtra("candidate_symbol",selected.getSymbol());
            startActivity(intent);
        });
    }

    private void loadCandidates() {
        String token = com.governance.etender.api.AdminSession.getToken(this);
        RetrofitClient.getApiService().getCandidates(token, electionId)
                .enqueue(new Callback<List<Nominee>>() {
            @Override
            public void onResponse(Call<List<Nominee>> call, Response<List<Nominee>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    adapter = new CandidateAdapter(response.body(), candidate -> {
                        btnProceed.setEnabled(true);
                        btnProceed.setAlpha(1.0f);
                    });
                    rvCandidates.setAdapter(adapter);
                } else {
                    Toast.makeText(CandidateActivity.this,
                        "Failed to load candidates.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Nominee>> call, Throwable t) {
                Toast.makeText(CandidateActivity.this,
                    "Failed to connect to server.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void checkHasVoted() {
        String token = com.governance.etender.api.AdminSession.getToken(this);
        RetrofitClient.getApiService().hasVoted(token, voterRegId, electionId).enqueue(new Callback<Boolean>() {
            @Override
            public void onResponse(Call<Boolean> call, Response<Boolean> response) {
                if (response.isSuccessful() && Boolean.TRUE.equals(response.body())) {
                    btnProceed.setEnabled(false);
                    btnProceed.setAlpha(0.5f);
                    new androidx.appcompat.app.AlertDialog.Builder(CandidateActivity.this)
                            .setTitle("Vote Already Cast")
                            .setMessage("You have already cast your vote in this election.")
                            .setPositiveButton("OK", (dialog, which) -> finish())
                            .setCancelable(false)
                            .show();
                }
            }

            @Override
            public void onFailure(Call<Boolean> call, Throwable t) {
                // Non-fatal — proceed normally; backend will reject duplicate votes on cast anyway.
            }
        });
    }
}
