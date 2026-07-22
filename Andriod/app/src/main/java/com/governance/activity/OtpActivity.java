package com.governance.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.governance.R;
import com.governance.api.RetrofitClient;
import com.google.android.material.button.MaterialButton;
import java.util.HashMap;
import java.util.Map;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OtpActivity extends AppCompatActivity {

    private EditText etOtp1, etOtp2, etOtp3, etOtp4, etOtp5, etOtp6;
    private MaterialButton btnVerify;
    private TextView tvTimer, tvResend, tvOtpSubtitle;

    private CountDownTimer countDownTimer;
    private static final long TIMER_DURATION = 5 * 60 * 1000L; // 5 minutes
    private int voterId;
    private String email, type;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp);

        voterId = getIntent().getIntExtra("voter_id", 0);
        email   = getIntent().getStringExtra("email");
        type    = getIntent().getStringExtra("type");

        if (type == null) type = "LOGIN";

        etOtp1 = findViewById(R.id.etOtp1); etOtp2 = findViewById(R.id.etOtp2);
        etOtp3 = findViewById(R.id.etOtp3); etOtp4 = findViewById(R.id.etOtp4);
        etOtp5 = findViewById(R.id.etOtp5); etOtp6 = findViewById(R.id.etOtp6);
        btnVerify = findViewById(R.id.btnVerify);
        tvTimer   = findViewById(R.id.tvTimer);
        tvResend  = findViewById(R.id.tvResend);

        if (email != null && !email.isEmpty()) {
            tvOtpSubtitle = findViewById(R.id.tvOtpSubtitle);
            tvOtpSubtitle.setText("A 6-digit OTP has been sent to " + email);
        }

        setupOtpBoxes();
        startCountdown();

        btnVerify.setOnClickListener(v -> verifyOtp());

        tvResend.setOnClickListener(v -> {
            if (!tvResend.isEnabled()) return;
            resendOtp();
        });
    }

    private void setupOtpBoxes() {
        EditText[] boxes = {etOtp1, etOtp2, etOtp3, etOtp4, etOtp5, etOtp6};
        for (int i = 0; i < boxes.length; i++) {
            final int index = i;
            boxes[index].addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
                @Override public void onTextChanged(CharSequence s, int st, int b, int c)   {}
                @Override
                public void afterTextChanged(Editable s) {
                    if (s.length() == 1 && index < boxes.length - 1) {
                        boxes[index + 1].requestFocus();
                    }
                    if (s.length() == 0 && index > 0) {
                        boxes[index - 1].requestFocus();
                    }
                }
            });
        }
    }

    private void verifyOtp() {
        String otp = etOtp1.getText().toString() + etOtp2.getText().toString()
                   + etOtp3.getText().toString() + etOtp4.getText().toString()
                   + etOtp5.getText().toString() + etOtp6.getText().toString();

        if (otp.length() < 6) {
            Toast.makeText(this, "Please enter a 6-digit OTP.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (type.equals("FORGOT_PASSWORD")) {
            verifyPasswordResetOtp(otp);
        } else {
            // Demo/Login check
            if (otp.equals("123456")) { // Production-এ API call হবে
                navigateToNext();
            } else {
                Toast.makeText(this, "Invalid OTP.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void verifyPasswordResetOtp(String otp) {
        btnVerify.setEnabled(false);
        btnVerify.setText("Verifying...");

        Map<String, String> body = new HashMap<>();
        body.put("email", email);
        body.put("otp", otp);

        RetrofitClient.getApiService().verifyResetOtp(body).enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                btnVerify.setEnabled(true);
                btnVerify.setText("Verify & Continue");
                if (response.isSuccessful()) {
                    countDownTimer.cancel();
                    Intent intent = new Intent(OtpActivity.this, ResetPasswordActivity.class);
                    intent.putExtra("email", email);
                    intent.putExtra("otp", otp);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(OtpActivity.this, "Invalid or expired OTP.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                btnVerify.setEnabled(true);
                btnVerify.setText("Verify & Continue");
                Toast.makeText(OtpActivity.this, "Server error.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void navigateToNext() {
        countDownTimer.cancel();
        Intent intent = new Intent(OtpActivity.this, com.governance.hub.HubActivity.class);
        intent.putExtra("voter_id", voterId);
        startActivity(intent);
        finishAffinity();
    }

    private void resendOtp() {
        // Implement resend API logic based on 'type'
        startCountdown();
        Toast.makeText(this, "OTP has been resent.", Toast.LENGTH_SHORT).show();
    }

    private void startCountdown() {
        tvResend.setEnabled(false);
        tvResend.setAlpha(0.4f);
        if (countDownTimer != null) countDownTimer.cancel();
        countDownTimer = new CountDownTimer(TIMER_DURATION, 1000) {
            @Override public void onTick(long ms) {
                tvTimer.setText(String.format("Expires in %02d:%02d", ms/60000, (ms%60000)/1000));
            }
            @Override public void onFinish() {
                tvTimer.setText("OTP expired");
                tvResend.setEnabled(true);
                tvResend.setAlpha(1.0f);
            }
        }.start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) countDownTimer.cancel();
    }
}
