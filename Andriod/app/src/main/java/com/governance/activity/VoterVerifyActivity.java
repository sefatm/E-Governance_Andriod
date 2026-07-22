package com.governance.activity;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.governance.R;
import com.governance.api.RetrofitClient;
import com.governance.model.VerifyRequest;
import com.governance.model.VerifyResponse;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Verifies the citizen's election-voter registration using NID + Date of Birth
 * (POST /api/voter/verify). On success, caches the returned voter_registration
 * id ("voter_reg_id") which is required as the voterId field when casting a
 * vote — this is distinct from the app account's login id.
 */
public class VoterVerifyActivity extends AppCompatActivity {

    private TextInputEditText etNid, etDob;
    private MaterialButton btnVerify;

    private int electionId;
    private String electionName, electionType;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_voter_verify);

        electionId   = getIntent().getIntExtra("election_id", 0);
        electionName = getIntent().getStringExtra("election_name");
        electionType = getIntent().getStringExtra("election_type");

        etNid     = findViewById(R.id.etNid);
        etDob     = findViewById(R.id.etDob);
        btnVerify = findViewById(R.id.btnVerify);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        etDob.setOnClickListener(v -> showDatePicker());

        btnVerify.setOnClickListener(v -> verifyVoter());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.YEAR, -18); // default near minimum voting age

        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    String dob = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                    etDob.setText(dob);
                },
                calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));

        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialog.show();
    }

    private void verifyVoter() {
        String nid = etNid.getText() != null ? etNid.getText().toString().trim() : "";
        String dob = etDob.getText() != null ? etDob.getText().toString().trim() : "";

        if (nid.isEmpty()) {
            etNid.setError("NID প্রদান করুন");
            return;
        }
        if (dob.isEmpty()) {
            Toast.makeText(this, "Please select birth date", Toast.LENGTH_SHORT).show();
            return;
        }

        btnVerify.setEnabled(false);
        btnVerify.setText("Verifying...");

        RetrofitClient.getApiService().verifyVoter(new VerifyRequest(nid, dob)).enqueue(new Callback<VerifyResponse>() {
            @Override
            public void onResponse(Call<VerifyResponse> call, Response<VerifyResponse> response) {
                btnVerify.setEnabled(true);
                btnVerify.setText("Verify");

                if (response.isSuccessful() && response.body() != null) {
                    VerifyResponse data = response.body();

                    SharedPreferences prefs = getSharedPreferences("evoting_prefs", MODE_PRIVATE);
                    prefs.edit()
                            .putInt("voter_reg_id", data.getVoterId())
                            .putString("voter_reg_name", data.getName())
                            .putString("voter_nid", nid)
                            .apply();

                    Toast.makeText(VoterVerifyActivity.this, "Voter verification successful.", Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(VoterVerifyActivity.this, CandidateActivity.class);
                    intent.putExtra("election_id", electionId);
                    intent.putExtra("election_name", electionName);
                    intent.putExtra("election_type", electionType);
                    startActivity(intent);
                    finish();
                } else {
                    String msg = "NID ও জন্ম তারিখ মিলছে না।";
                    if (response.errorBody() != null) {
                        try {
                            String err = response.errorBody().string();
                            if (err.contains("message")) {
                                msg = err.replaceAll(".*\"message\"\\s*:\\s*\"([^\"]*)\".*", "$1");
                            }
                        } catch (Exception ignored) { }
                    }
                    Toast.makeText(VoterVerifyActivity.this, msg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<VerifyResponse> call, Throwable t) {
                btnVerify.setEnabled(true);
                btnVerify.setText("Verify");
                Toast.makeText(VoterVerifyActivity.this, "Server এর সাথে সংযোগ ব্যর্থ হয়েছে।", Toast.LENGTH_LONG).show();
            }
        });
    }
}
