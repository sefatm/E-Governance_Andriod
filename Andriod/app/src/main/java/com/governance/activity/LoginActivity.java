package com.governance.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.governance.R;
import com.governance.api.RetrofitClient;
import com.governance.etender.api.AdminSession;
import com.governance.model.AuthResponse;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin, btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etEmail     = findViewById(R.id.etEmail);
        etPassword  = findViewById(R.id.etPassword);
        btnLogin    = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);

        ImageView ivLogo = findViewById(R.id.ivECLogo);
        Glide.with(this)
             .load(R.drawable.logo_govt)
             .override(300, 300) // Avoid "Canvas: trying to draw too large bitmap"
             .into(ivLogo);

        btnLogin.setOnClickListener(v -> attemptLogin());

        findViewById(R.id.tvForgotPassword).setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, ForgotPasswordActivity.class));
        });

        btnRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        findViewById(R.id.tvHelpline).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:105"));
            startActivity(intent);
        });
    }

    private void attemptLogin() {
        String email     = etEmail.getText()    != null ? etEmail.getText().toString().trim()    : "";
        String password  = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

        // Basic validation
        if (email.isEmpty())    {
            etEmail.setError("Enter Email Address");
            return; }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid Email");
            return; }
        if (password.isEmpty())    {
            etPassword.setError("Enter Password");
            return; }

        btnLogin.setEnabled(false);
        btnLogin.setText("Verifying...");

        Map<String, String> body = new HashMap<>();
        body.put("email", email);
        body.put("password", password);

        RetrofitClient.getApiService().login(body).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                btnLogin.setEnabled(true);
                btnLogin.setText("Login");

                if (response.isSuccessful() && response.body() != null && response.body().getToken() != null) {
                    AuthResponse data = response.body();

                    // Shared session used by every module (admin + citizen alike)
                    AdminSession.save(LoginActivity.this,
                            data.getId(), data.getName(), data.getEmail(),
                            data.getRole(), data.getPhotoUrl(), data.getToken(), data.getRefreshToken());

                    // Backward-compatible prefs used by HubActivity for the welcome text
                    SharedPreferences prefs = getSharedPreferences("evoting_prefs", MODE_PRIVATE);
                    prefs.edit()
                         .putInt("voter_id",   data.getId())
                         .putString("voter_name", data.getName())
                         .putString("voter_email", data.getEmail())
                         .putString("voter_role",  data.getRole() != null ? data.getRole() : "Citizen")
                         .apply();

                    // No backend 2FA — go straight to Hub
                    Intent intent = new Intent(LoginActivity.this, com.governance.hub.HubActivity.class);
                    startActivity(intent);
                    finishAffinity();
                } else {
                    String msg = "Invalid Email or Password.";
                    if (response.errorBody() != null) {
                        try {
                            String err = response.errorBody().string();
                            if (err.contains("message")) {
                                msg = err.replaceAll(".*\"message\"\\s*:\\s*\"([^\"]*)\".*", "$1");
                            }
                        } catch (Exception ignored) { }
                    }
                    Toast.makeText(LoginActivity.this, msg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                btnLogin.setEnabled(true);
                btnLogin.setText("Login");
                Toast.makeText(LoginActivity.this,
                    "Unable to connect to server.", Toast.LENGTH_LONG).show();
            }
        });
    }
}
