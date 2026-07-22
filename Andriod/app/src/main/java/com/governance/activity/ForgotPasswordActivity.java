package com.governance.activity;

import android.content.Intent;
import android.os.Bundle;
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

public class ForgotPasswordActivity extends AppCompatActivity {

    private TextInputEditText etEmail;
    private MaterialButton btnResetPassword;
    private ImageButton btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        etEmail          = findViewById(R.id.etEmail);
        btnResetPassword = findViewById(R.id.btnResetPassword);
        btnBack          = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());
        btnResetPassword.setOnClickListener(v -> performPasswordReset());
    }

    private void performPasswordReset() {
        String email = etEmail.getText().toString().trim();

        if (email.isEmpty()) {
            etEmail.setError("Enter registered email");
            return;
        }

        btnResetPassword.setEnabled(false);
        btnResetPassword.setText("Sending OTP...");

        Map<String, String> body = new HashMap<>();
        body.put("email", email);

        RetrofitClient.getApiService().forgotPassword(body).enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                btnResetPassword.setEnabled(true);
                btnResetPassword.setText("Send Reset Link");

                if (response.isSuccessful()) {
                    Toast.makeText(ForgotPasswordActivity.this, "OTP sent to your email.", Toast.LENGTH_SHORT).show();
                    
                    Intent intent = new Intent(ForgotPasswordActivity.this, OtpActivity.class);
                    intent.putExtra("email", email);
                    intent.putExtra("type", "FORGOT_PASSWORD");
                    startActivity(intent);
                } else {
                    Toast.makeText(ForgotPasswordActivity.this, "Email not found or error occurred.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                btnResetPassword.setEnabled(true);
                btnResetPassword.setText("Send Reset Link");
                Toast.makeText(ForgotPasswordActivity.this, "Server error occurred.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
