package com.governance.familycard.admin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.governance.R;
import com.governance.etender.api.AdminSession;
import com.governance.etender.api.ETenderRetrofitClient;
import com.governance.etender.model.AdminLoginResponse;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FamilyCardAdminLoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_familycard_admin_login);

        etEmail    = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin   = findViewById(R.id.btnLogin);

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());
        btnLogin.setOnClickListener(v -> login());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (AdminSession.isLoggedIn(this)) {
            startActivity(new Intent(this, FamilyCardAdminDashboardActivity.class));
            finish();
        }
    }

    private void login() {
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        if (email.isEmpty()) { etEmail.setError("Required"); return; }
        if (password.isEmpty()) { etPassword.setError("Required"); return; }

        btnLogin.setEnabled(false);
        btnLogin.setText("Logging in...");

        Map<String, String> body = new HashMap<>();
        body.put("email", email);
        body.put("password", password);

        ETenderRetrofitClient.getApiService().login(body).enqueue(new Callback<AdminLoginResponse>() {
            @Override
            public void onResponse(Call<AdminLoginResponse> call, Response<AdminLoginResponse> response) {
                btnLogin.setEnabled(true);
                btnLogin.setText("Login");

                if (response.isSuccessful() && response.body() != null && response.body().getToken() != null) {
                    AdminLoginResponse data = response.body();
                    AdminSession.save(FamilyCardAdminLoginActivity.this,
                            data.getId(), data.getName(), data.getEmail(),
                            data.getRole(), data.getToken(), data.getRefreshToken());

                    startActivity(new Intent(FamilyCardAdminLoginActivity.this, FamilyCardAdminDashboardActivity.class));
                    finish();
                } else {
                    Toast.makeText(FamilyCardAdminLoginActivity.this, "Invalid email or password.", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<AdminLoginResponse> call, Throwable t) {
                btnLogin.setEnabled(true);
                btnLogin.setText("Login");
                Toast.makeText(FamilyCardAdminLoginActivity.this, "Server connection failed.", Toast.LENGTH_LONG).show();
            }
        });
    }
}
