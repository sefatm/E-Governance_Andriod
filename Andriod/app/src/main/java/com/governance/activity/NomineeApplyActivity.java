package com.governance.activity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.governance.R;
import com.governance.api.RetrofitClient;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Map;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NomineeApplyActivity extends AppCompatActivity {

    private TextInputEditText etName, etFathersName, etMothersName, etNid,
            etMobile, etDob, etParty, etSymbol, etArea;
    private MaterialButton btnSubmit;
    private int electionId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nominee_apply);

        electionId = getIntent().getIntExtra("election_id", -1);

        etName        = findViewById(R.id.etName);
        etFathersName = findViewById(R.id.etFathersName);
        etMothersName = findViewById(R.id.etMothersName);
        etNid         = findViewById(R.id.etNid);
        etMobile      = findViewById(R.id.etMobile);
        etDob         = findViewById(R.id.etDob);
        etParty       = findViewById(R.id.etParty);
        etSymbol      = findViewById(R.id.etSymbol);
        etArea        = findViewById(R.id.etArea);
        btnSubmit     = findViewById(R.id.btnSubmit);

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());
        btnSubmit.setOnClickListener(v -> submitNomination());
    }

    private void submitNomination() {
        String name        = text(etName);
        String fathersName = text(etFathersName);
        String mothersName = text(etMothersName);
        String nid         = text(etNid);
        String mobile      = text(etMobile);
        String dob         = text(etDob);
        String party       = text(etParty);
        String symbol      = text(etSymbol);
        String area        = text(etArea);

        if (name.isEmpty() || nid.isEmpty() || mobile.isEmpty() || dob.isEmpty()) {
            Toast.makeText(this, "Name, NID, Mobile and Birth Date are required.", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSubmit.setEnabled(false);

        SharedPreferences prefs = getSharedPreferences("evoting_prefs", MODE_PRIVATE);
        String token = "Bearer " + prefs.getString("auth_token", "");

        // Determine electionType from electionId if available via intent
        String electionType = getIntent().getStringExtra("election_type");
        if (electionType == null) electionType = "";

        RequestBody placeholder = RequestBody.create(MediaType.parse("text/plain"), "");

        // dummy symbol file part (no file picker in this version)
        MultipartBody.Part symbolFilePart = MultipartBody.Part.createFormData("symbolFile", "");

        RetrofitClient.getApiService().createNominee(
                token,
                rb(name), rb(fathersName), rb(mothersName), rb(nid), rb(mobile),
                rb(dob), rb(electionType), rb(area), rb(party), rb(symbol),
                symbolFilePart
        ).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                btnSubmit.setEnabled(true);
                if (response.isSuccessful()) {
                    Toast.makeText(NomineeApplyActivity.this,
                            "Nomination submitted. Please wait for approval.", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    Toast.makeText(NomineeApplyActivity.this,
                            "Failed to submit. Please try again.", Toast.LENGTH_SHORT).show();
                }
            }
            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                btnSubmit.setEnabled(true);
                Toast.makeText(NomineeApplyActivity.this, "Network error.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String text(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private RequestBody rb(String value) {
        return RequestBody.create(MediaType.parse("text/plain"), value);
    }
}
