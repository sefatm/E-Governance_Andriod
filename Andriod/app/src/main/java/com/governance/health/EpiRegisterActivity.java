package com.governance.health;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.governance.R;
import com.governance.health.api.HealthRetrofitClient;
import com.governance.health.model.EpiChild;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EpiRegisterActivity extends AppCompatActivity {

    private TextInputEditText etChildName, etDateOfBirth, etGender, etFatherName, etMotherName,
            etGuardianNid, etGuardianPhone, etGuardianEmail, etAddress, etWard, etUnionName, etUpazila, etDistrict;
    private MaterialButton btnSubmit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_epi_register);

        etChildName     = findViewById(R.id.etChildName);
        etDateOfBirth   = findViewById(R.id.etDateOfBirth);
        etGender        = findViewById(R.id.etGender);
        etFatherName    = findViewById(R.id.etFatherName);
        etMotherName    = findViewById(R.id.etMotherName);
        etGuardianNid   = findViewById(R.id.etGuardianNid);
        etGuardianPhone = findViewById(R.id.etGuardianPhone);
        etGuardianEmail = findViewById(R.id.etGuardianEmail);
        etAddress       = findViewById(R.id.etAddress);
        etWard          = findViewById(R.id.etWard);
        etUnionName     = findViewById(R.id.etUnionName);
        etUpazila       = findViewById(R.id.etUpazila);
        etDistrict      = findViewById(R.id.etDistrict);
        btnSubmit       = findViewById(R.id.btnSubmit);

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        etDateOfBirth.setFocusable(false);
        etDateOfBirth.setOnClickListener(v -> showDatePicker());

        btnSubmit.setOnClickListener(v -> submit());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    String dob = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                    etDateOfBirth.setText(dob);
                },
                calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));

        // A child being registered can't have a birth date in the future
        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialog.show();
    }

    private void submit() {
        String childName = textOf(etChildName);
        String dateOfBirth = textOf(etDateOfBirth);
        String gender = textOf(etGender);
        String fatherName = textOf(etFatherName);
        String motherName = textOf(etMotherName);
        String guardianNid = textOf(etGuardianNid);
        String guardianPhone = textOf(etGuardianPhone);
        String guardianEmail = textOf(etGuardianEmail);
        String address = textOf(etAddress);
        String ward = textOf(etWard);
        String unionName = textOf(etUnionName);
        String upazila = textOf(etUpazila);
        String district = textOf(etDistrict);

        if (childName.isEmpty()) { etChildName.setError("Required"); return; }
        if (dateOfBirth.isEmpty()) { etDateOfBirth.setError("Required"); return; }
        if (gender.isEmpty()) { etGender.setError("Required"); return; }
        if (fatherName.isEmpty()) { etFatherName.setError("Required"); return; }
        if (motherName.isEmpty()) { etMotherName.setError("Required"); return; }
        if (guardianPhone.isEmpty()) { etGuardianPhone.setError("Required"); return; }

        EpiChild child = new EpiChild();
        child.setChildName(childName);
        child.setDateOfBirth(dateOfBirth);
        child.setGender(gender);
        child.setFatherName(fatherName);
        child.setMotherName(motherName);
        child.setGuardianNid(guardianNid.isEmpty() ? null : guardianNid);
        child.setGuardianPhone(guardianPhone);
        child.setGuardianEmail(guardianEmail.isEmpty() ? null : guardianEmail);
        child.setAddress(address.isEmpty() ? null : address);
        child.setWard(ward.isEmpty() ? null : ward);
        child.setUnionName(unionName.isEmpty() ? null : unionName);
        child.setUpazila(upazila.isEmpty() ? null : upazila);
        child.setDistrict(district.isEmpty() ? null : district);

        btnSubmit.setEnabled(false);
        btnSubmit.setText("Registering...");

        HealthRetrofitClient.getApiService().registerChild(child).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                btnSubmit.setEnabled(true);
                btnSubmit.setText(getString(R.string.register_child));

                if (response.isSuccessful() && response.body() != null) {
                    Object cardNoObj = response.body().get("cardNo");
                    String cardNo = cardNoObj != null ? cardNoObj.toString() : "-";

                    new AlertDialog.Builder(EpiRegisterActivity.this)
                            .setTitle("Registration Successful")
                            .setMessage("Your child's EPI card number: " + cardNo +
                                    "\n\nVaccination schedule will be available after approval. Please save the card number.")
                            .setPositiveButton("OK", (dialog, which) -> finish())
                            .setCancelable(false)
                            .show();
                } else {
                    String msg = "Failed to register.";
                    try {
                        if (response.errorBody() != null) {
                            String errJson = response.errorBody().string();
                            org.json.JSONObject obj = new org.json.JSONObject(errJson);
                            if (obj.has("message")) msg = obj.getString("message");
                        }
                    } catch (Exception ignored) { }
                    Toast.makeText(EpiRegisterActivity.this, msg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                btnSubmit.setEnabled(true);
                btnSubmit.setText(getString(R.string.register_child));
                Toast.makeText(EpiRegisterActivity.this, "Server connection failed.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private String textOf(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}
