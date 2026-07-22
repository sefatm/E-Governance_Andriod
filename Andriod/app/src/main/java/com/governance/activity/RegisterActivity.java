package com.governance.activity;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.governance.R;
import com.governance.api.RetrofitClient;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etName, etEmail, etPassword, etConfirmPassword;
    private AutoCompleteTextView spinnerRole;
    private MaterialButton btnRegisterSubmit;
    private ImageButton btnBack;

    // Display label (shown in dropdown) → backend role string (app_user.role)
    // Final role is re-assigned by Super Admin at approval time; this is only
    // the "requested role" shown to the Super Admin for reference.
    private static final String[] ROLE_LABELS = {"CITIZEN", "E-TENDER ADMIN", "EPI ADMIN", "E-VOTING ADMIN"};
    private static final String[] ROLE_VALUES = {"Citizen", "Department Officer", "Health / Sanitation Officer", "ElectionOfficer"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etName            = findViewById(R.id.etName);
        etEmail           = findViewById(R.id.etEmail);
        etPassword        = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        spinnerRole       = findViewById(R.id.spinnerRole);
        btnRegisterSubmit = findViewById(R.id.btnRegisterSubmit);
        btnBack           = findViewById(R.id.btnBack);

        // Setup Role Spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, ROLE_LABELS);
        spinnerRole.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());
        btnRegisterSubmit.setOnClickListener(v -> performRegistration());
    }

    private void performRegistration() {
        String name     = etName.getText().toString().trim();
        String email    = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirm  = etConfirmPassword.getText().toString().trim();
        String roleLabel = spinnerRole.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || roleLabel.isEmpty()) {
            Toast.makeText(this, "Please fill in all details.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid Email");
            return;
        }

        if (!password.equals(confirm)) {
            etConfirmPassword.setError("Passwords do not match");
            return;
        }

        if (password.length() < 6) {
            etPassword.setError("Password must be at least 6 characters");
            return;
        }

        btnRegisterSubmit.setEnabled(false);
        btnRegisterSubmit.setText("Registering...");

        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("email", email);
        body.put("password", password);
        body.put("role", mapRole(roleLabel));

        RetrofitClient.getApiService().register(body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                btnRegisterSubmit.setEnabled(true);
                btnRegisterSubmit.setText("Create Account");

                if (response.isSuccessful()) {
                    Toast.makeText(RegisterActivity.this,
                            "Account created. You can login after approval.",
                            Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    String msg = "Registration failed. Email might already exist.";
                    if (response.errorBody() != null) {
                        try {
                            String err = response.errorBody().string();
                            if (err.contains("message")) {
                                msg = err.replaceAll(".*\"message\"\\s*:\\s*\"([^\"]*)\".*", "$1");
                            }
                        } catch (Exception ignored) { }
                    }
                    Toast.makeText(RegisterActivity.this, msg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                btnRegisterSubmit.setEnabled(true);
                btnRegisterSubmit.setText("Create Account");
                Toast.makeText(RegisterActivity.this, "Server error occurred.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String mapRole(String label) {
        for (int i = 0; i < ROLE_LABELS.length; i++) {
            if (ROLE_LABELS[i].equalsIgnoreCase(label)) return ROLE_VALUES[i];
        }
        return "Citizen";
    }
}
