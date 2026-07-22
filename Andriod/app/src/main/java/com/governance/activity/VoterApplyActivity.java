package com.governance.activity;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.governance.R;
import com.governance.api.RetrofitClient;
import com.google.android.material.button.MaterialButton;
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

/**
 * Lets a citizen who is not yet on the voter roll register themselves
 * (POST /api/voter/create). Distinct from VoterVerifyActivity, which only
 * looks up an *existing* voter_registration record by NID + DOB.
 */
public class VoterApplyActivity extends AppCompatActivity {

    private TextInputEditText etName, etDob, etFatherName, etMotherName, etNid,
            etMobile, etEmail, etDistrict, etUpazila, etArea, etAddress;
    private AutoCompleteTextView ddGender, ddElectionType, ddZone, ddCenter;
    private MaterialButton btnSubmit;

    private final List<Map<String, Object>> zones = new ArrayList<>();
    private final List<Map<String, Object>> centers = new ArrayList<>();
    private Integer selectedZoneId, selectedCenterId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_voter_apply);

        etName        = findViewById(R.id.etName);
        etDob         = findViewById(R.id.etDob);
        etFatherName  = findViewById(R.id.etFatherName);
        etMotherName  = findViewById(R.id.etMotherName);
        etNid         = findViewById(R.id.etNid);
        etMobile      = findViewById(R.id.etMobile);
        etEmail       = findViewById(R.id.etEmail);
        etDistrict    = findViewById(R.id.etDistrict);
        etUpazila     = findViewById(R.id.etUpazila);
        etArea        = findViewById(R.id.etArea);
        etAddress     = findViewById(R.id.etAddress);
        ddGender       = findViewById(R.id.ddGender);
        ddElectionType = findViewById(R.id.ddElectionType);
        ddZone         = findViewById(R.id.ddZone);
        ddCenter       = findViewById(R.id.ddCenter);
        btnSubmit      = findViewById(R.id.btnSubmit);

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        etDob.setOnClickListener(v -> showDatePicker());

        setupStaticDropdowns();
        loadZones();

        ddZone.setOnItemClickListener((parent, view, position, id) -> {
            Map<String, Object> zone = zones.get(position);
            selectedZoneId = (Integer) zone.get("id");
            selectedCenterId = null;
            ddCenter.setText("", false);
            loadCentersForZone(selectedZoneId);
        });

        ddCenter.setOnItemClickListener((parent, view, position, id) -> {
            Map<String, Object> center = centers.get(position);
            selectedCenterId = (Integer) center.get("id");
        });

        btnSubmit.setOnClickListener(v -> submit());
    }

    private void setupStaticDropdowns() {
        String[] genders = {"Male", "Female", "Other"};
        ddGender.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, genders));

        String[] electionTypes = {"National Election", "Union Parishad", "Municipality", "Upazila Parishad"};
        ddElectionType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, electionTypes));
    }

    private void loadZones() {
        RetrofitClient.getApiService().getAllZones().enqueue(new Callback<List<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<List<Map<String, Object>>> call, Response<List<Map<String, Object>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    zones.clear();
                    zones.addAll(response.body());
                    List<String> names = new ArrayList<>();
                    for (Map<String, Object> z : zones) names.add(String.valueOf(z.get("name")));
                    ddZone.setAdapter(new ArrayAdapter<>(VoterApplyActivity.this,
                            android.R.layout.simple_dropdown_item_1line, names));
                }
            }

            @Override
            public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {
                Toast.makeText(VoterApplyActivity.this, "Failed to load voting zones.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadCentersForZone(int zoneId) {
        RetrofitClient.getApiService().getCentersByZone(zoneId).enqueue(new Callback<List<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<List<Map<String, Object>>> call, Response<List<Map<String, Object>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    centers.clear();
                    centers.addAll(response.body());
                    List<String> names = new ArrayList<>();
                    for (Map<String, Object> c : centers) names.add(String.valueOf(c.get("name")));
                    ddCenter.setAdapter(new ArrayAdapter<>(VoterApplyActivity.this,
                            android.R.layout.simple_dropdown_item_1line, names));
                }
            }

            @Override
            public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {
                Toast.makeText(VoterApplyActivity.this, "Failed to load polling centers.", Toast.LENGTH_SHORT).show();
            }
        });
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

    private void submit() {
        String name       = textOf(etName);
        String dob         = textOf(etDob);
        String fatherName  = textOf(etFatherName);
        String motherName  = textOf(etMotherName);
        String nid         = textOf(etNid);
        String mobile      = textOf(etMobile);
        String email       = textOf(etEmail);
        String district    = textOf(etDistrict);
        String upazila      = textOf(etUpazila);
        String area         = textOf(etArea);
        String address      = textOf(etAddress);
        String gender        = ddGender.getText() != null ? ddGender.getText().toString().trim() : "";
        String electionType  = ddElectionType.getText() != null ? ddElectionType.getText().toString().trim() : "";

        if (name.isEmpty())   { etName.setError("Name is required"); return; }
        if (dob.isEmpty())    { Toast.makeText(this, "Select date of birth", Toast.LENGTH_SHORT).show(); return; }
        if (nid.isEmpty())    { etNid.setError("NID is required"); return; }
        if (mobile.isEmpty()) { etMobile.setError("Mobile number is required"); return; }
        if (gender.isEmpty()) { Toast.makeText(this, "Select gender", Toast.LENGTH_SHORT).show(); return; }

        btnSubmit.setEnabled(false);
        btnSubmit.setText("Submitting...");

        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("dob", dob);
        body.put("gender", gender);
        body.put("fatherName", fatherName);
        body.put("motherName", motherName);
        body.put("nid", nid);
        body.put("mobile", mobile);
        body.put("email", email);
        body.put("district", district);
        body.put("upazila", upazila);
        body.put("area", area);
        body.put("address", address);
        body.put("electionType", electionType);
        body.put("registrationDate", new java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new java.util.Date()));
        if (selectedZoneId != null)   body.put("zoneId", selectedZoneId);
        if (selectedCenterId != null) body.put("centerId", selectedCenterId);

        String token = com.governance.etender.api.AdminSession.getToken(this);

        RetrofitClient.getApiService().createVoterRegistration(token, body)
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override
                    public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                        btnSubmit.setEnabled(true);
                        btnSubmit.setText(getString(R.string.submit_application));

                        if (response.isSuccessful()) {
                            Toast.makeText(VoterApplyActivity.this,
                                    "Voter registration application submitted. Please wait for approval.", Toast.LENGTH_LONG).show();
                            finish();
                        } else {
                            Toast.makeText(VoterApplyActivity.this, errorMessage(response, "Failed to submit application."),
                                    Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                        btnSubmit.setEnabled(true);
                        btnSubmit.setText(getString(R.string.submit_application));
                        Toast.makeText(VoterApplyActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private String textOf(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private String errorMessage(Response<?> response, String fallback) {
        if (response.errorBody() != null) {
            try {
                String err = response.errorBody().string();
                if (err.contains("message")) {
                    return err.replaceAll(".*\"message\"\\s*:\\s*\"([^\"]*)\".*", "$1");
                }
            } catch (Exception ignored) { }
        }
        return fallback;
    }
}
