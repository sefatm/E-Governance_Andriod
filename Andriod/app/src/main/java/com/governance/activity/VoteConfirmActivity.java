package com.governance.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import android.widget.TextView;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatActivity;

import com.governance.R;
import com.governance.api.RetrofitClient;
import com.governance.model.VoteRequest;
import com.google.android.material.button.MaterialButton;

import java.util.Map;
import org.json.JSONObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VoteConfirmActivity extends AppCompatActivity {
    private int    electionId, candidateId, voterId;
    private String electionName, candidateName, candidateParty, candidateSymbol;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vote_confirm);

        electionId     = getIntent().getIntExtra("election_id",  0);
        electionName   = getIntent().getStringExtra("election_name");
        candidateId    = getIntent().getIntExtra("candidate_id", 0);
        candidateName  = getIntent().getStringExtra("candidate_name");
        candidateParty = getIntent().getStringExtra("candidate_party");
        candidateSymbol= getIntent().getStringExtra("candidate_symbol");

        SharedPreferences prefs = getSharedPreferences("evoting_prefs", MODE_PRIVATE);
        voterId = prefs.getInt("voter_reg_id", 0);
        String voterNid = prefs.getString("voter_nid", "");

        if (voterId == 0) {
            Toast.makeText(this, "Voter not verified. Please try again.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        ((TextView) findViewById(R.id.tvElectionName)).setText(electionName);
        ((TextView) findViewById(R.id.tvCandidateName)).setText(candidateName);
        ((TextView) findViewById(R.id.tvPartySymbol)).setText(candidateParty + " · " + candidateSymbol);
        ((TextView) findViewById(R.id.tvVoterNid)).setText(voterNid);

        MaterialButton btnSubmit = findViewById(R.id.btnSubmitVote);
        MaterialButton btnCancel = findViewById(R.id.btnCancel);

        btnSubmit.setOnClickListener(v -> submitVote());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void submitVote() {
        MaterialButton btnSubmit = findViewById(R.id.btnSubmitVote);
        btnSubmit.setEnabled(false);
        btnSubmit.setText("Submitting...");

        VoteRequest req = new VoteRequest(electionId, candidateId, voterId);
        String token = com.governance.etender.api.AdminSession.getToken(this);

        RetrofitClient.getApiService().castVote(token, req).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful()) {
                    Intent intent = new Intent(VoteConfirmActivity.this, SuccessActivity.class);
                    intent.putExtra("election_name", electionName);
                    startActivity(intent);
                    finishAffinity();
                } else {
                    btnSubmit.setEnabled(true);
                    btnSubmit.setText("Submit Vote");
                    String msg = "Failed to submit vote.";
                    try {
                        if (response.errorBody() != null) {
                            JSONObject err = new JSONObject(response.errorBody().string());
                            msg = err.optString("message", msg);
                        }
                    } catch (Exception ignored) {}
                    Toast.makeText(VoteConfirmActivity.this, msg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                btnSubmit.setEnabled(true);
                btnSubmit.setText("Submit Vote");
                Toast.makeText(VoteConfirmActivity.this,
                        "Server connection failed.", Toast.LENGTH_LONG).show();
            }
        });
    }
}
