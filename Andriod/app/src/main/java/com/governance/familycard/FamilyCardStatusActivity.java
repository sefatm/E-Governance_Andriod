package com.governance.familycard;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.governance.R;
import com.governance.familycard.api.FamilyCardRetrofitClient;
import com.governance.familycard.model.FamilyCardStatusResponse;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FamilyCardStatusActivity extends AppCompatActivity {

    private TextInputEditText etNid;
    private MaterialButton btnCheck;
    private View cardResult, tvNotFound;
    private MaterialCardView cvStatusIcon;
    private ImageView ivStatusIcon;
    private TextView tvStatusLabel, tvHolderName, tvCardNo, tvRejectionReason;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_familycard_status);

        etNid             = findViewById(R.id.etNid);
        btnCheck          = findViewById(R.id.btnCheck);
        cardResult        = findViewById(R.id.cardResult);
        tvNotFound        = findViewById(R.id.tvNotFound);
        cvStatusIcon      = findViewById(R.id.cvStatusIcon);
        ivStatusIcon      = findViewById(R.id.ivStatusIcon);
        tvStatusLabel     = findViewById(R.id.tvStatusLabel);
        tvHolderName      = findViewById(R.id.tvHolderName);
        tvCardNo          = findViewById(R.id.tvCardNo);
        tvRejectionReason = findViewById(R.id.tvRejectionReason);

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());
        btnCheck.setOnClickListener(v -> checkStatus());
    }

    private void checkStatus() {
        String nid = etNid.getText() != null ? etNid.getText().toString().trim() : "";
        if (nid.isEmpty()) { etNid.setError("Required"); return; }

        cardResult.setVisibility(View.GONE);
        tvNotFound.setVisibility(View.GONE);

        btnCheck.setEnabled(false);
        btnCheck.setText("Checking...");

        FamilyCardRetrofitClient.getApiService().checkByNid(nid).enqueue(new Callback<FamilyCardStatusResponse>() {
            @Override
            public void onResponse(Call<FamilyCardStatusResponse> call, Response<FamilyCardStatusResponse> response) {
                btnCheck.setEnabled(true);
                btnCheck.setText(getString(R.string.check_status));

                if (response.isSuccessful() && response.body() != null) {
                    FamilyCardStatusResponse data = response.body();
                    String status = data.getStatus() != null ? data.getStatus() : "Pending";

                    String name = (data.getHolderName() != null && !data.getHolderName().isEmpty() ? data.getHolderName() : "-");
                    tvHolderName.setText(getString(R.string.card_holder_label, name));
                    
                    String cardNo = (data.getCardNo() != null && !data.getCardNo().isEmpty() ? data.getCardNo() : "Not assigned yet");
                    tvCardNo.setText(getString(R.string.card_number_label, cardNo));

                    switch (status) {
                        case "Approved":
                            tvStatusLabel.setText("Approved");
                            tvStatusLabel.setTextColor(getResources().getColor(R.color.success_green));
                            cvStatusIcon.setCardBackgroundColor(getResources().getColor(R.color.success_bg));
                            ivStatusIcon.setImageResource(R.drawable.ic_check_circle);
                            ivStatusIcon.setColorFilter(getResources().getColor(R.color.success_green));
                            tvRejectionReason.setVisibility(View.GONE);
                            break;
                        case "Rejected":
                            tvStatusLabel.setText("Rejected");
                            tvStatusLabel.setTextColor(getResources().getColor(R.color.error_red));
                            cvStatusIcon.setCardBackgroundColor(getResources().getColor(R.color.error_bg));
                            ivStatusIcon.setImageResource(R.drawable.ic_check_circle);
                            ivStatusIcon.setColorFilter(getResources().getColor(R.color.error_red));
                            if (data.getRejectionReason() != null && !data.getRejectionReason().isEmpty()) {
                                tvRejectionReason.setText("Reason: " + data.getRejectionReason());
                                tvRejectionReason.setVisibility(View.VISIBLE);
                            } else {
                                tvRejectionReason.setVisibility(View.GONE);
                            }
                            break;
                        default:
                            tvStatusLabel.setText("Pending");
                            tvStatusLabel.setTextColor(getResources().getColor(R.color.warning_orange));
                            cvStatusIcon.setCardBackgroundColor(getResources().getColor(R.color.warning_bg));
                            ivStatusIcon.setImageResource(R.drawable.ic_clock);
                            ivStatusIcon.setColorFilter(getResources().getColor(R.color.warning_orange));
                            tvRejectionReason.setVisibility(View.GONE);
                    }

                    cardResult.setVisibility(View.VISIBLE);
                } else {
                    tvNotFound.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<FamilyCardStatusResponse> call, Throwable t) {
                btnCheck.setEnabled(true);
                btnCheck.setText(getString(R.string.check_status));
                Toast.makeText(FamilyCardStatusActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
}
