package com.governance.etender.admin;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.governance.R;
import com.governance.etender.api.AdminSession;
import com.governance.etender.api.ETenderRetrofitClient;
import com.governance.etender.model.ETenderNotice;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Calendar;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ETenderNoticeFormActivity extends AppCompatActivity {

    private TextInputEditText etTenderNo, etTitle, etCategory, etDescription,
            etEstimatedCost, etEmdAmount, etStartDate, etEndDate, etWorkLocation;
    private MaterialButton btnSave;
    private TextView tvHeaderTitle;

    private int editId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_etender_notice_form);

        etTenderNo      = findViewById(R.id.etTenderNo);
        etTitle         = findViewById(R.id.etTitle);
        etCategory      = findViewById(R.id.etCategory);
        etDescription   = findViewById(R.id.etDescription);
        etEstimatedCost = findViewById(R.id.etEstimatedCost);
        etEmdAmount     = findViewById(R.id.etEmdAmount);
        etStartDate     = findViewById(R.id.etStartDate);
        etEndDate       = findViewById(R.id.etEndDate);
        etWorkLocation  = findViewById(R.id.etWorkLocation);
        btnSave         = findViewById(R.id.btnSave);
        tvHeaderTitle   = findViewById(R.id.tvHeaderTitle);

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        editId = getIntent().getIntExtra("notice_id", -1);
        if (editId != -1) {
            tvHeaderTitle.setText("Edit Tender Notice");
            prefill();
        }

        btnSave.setOnClickListener(v -> save());

        etStartDate.setFocusable(false);
        etStartDate.setOnClickListener(v -> showDatePicker(etStartDate));

        etEndDate.setFocusable(false);
        etEndDate.setOnClickListener(v -> showDatePicker(etEndDate));
    }

    private void showDatePicker(TextInputEditText target) {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    String date = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth);
                    target.setText(date);
                },
                calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));

        dialog.show();
    }

    private void prefill() {
        etTenderNo.setText(getIntent().getStringExtra("tenderNo"));
        etTitle.setText(getIntent().getStringExtra("title"));
        etCategory.setText(getIntent().getStringExtra("category"));
        etDescription.setText(getIntent().getStringExtra("description"));
        double estCost = getIntent().getDoubleExtra("estimatedCost", -1);
        double emd = getIntent().getDoubleExtra("emdAmount", -1);
        if (estCost >= 0) etEstimatedCost.setText(String.valueOf(estCost));
        if (emd >= 0) etEmdAmount.setText(String.valueOf(emd));
        etStartDate.setText(getIntent().getStringExtra("startDate"));
        etEndDate.setText(getIntent().getStringExtra("endDate"));
        etWorkLocation.setText(getIntent().getStringExtra("workLocation"));
    }

    private void save() {
        String tenderNo = textOf(etTenderNo);
        String title = textOf(etTitle);
        String category = textOf(etCategory);
        String description = textOf(etDescription);
        String estimatedCostStr = textOf(etEstimatedCost);
        String emdAmountStr = textOf(etEmdAmount);
        String startDate = textOf(etStartDate);
        String endDate = textOf(etEndDate);
        String workLocation = textOf(etWorkLocation);

        if (tenderNo.isEmpty()) { etTenderNo.setError("Required"); return; }
        if (title.isEmpty()) { etTitle.setError("Required"); return; }
        if (estimatedCostStr.isEmpty()) { etEstimatedCost.setError("Required"); return; }
        if (emdAmountStr.isEmpty()) { etEmdAmount.setError("Required"); return; }
        if (startDate.isEmpty()) { etStartDate.setError("Required"); return; }
        if (endDate.isEmpty()) { etEndDate.setError("Required"); return; }

        ETenderNotice notice = new ETenderNotice();
        notice.setTenderNo(tenderNo);
        notice.setTitle(title);
        notice.setCategory(category.isEmpty() ? null : category);
        notice.setDescription(description.isEmpty() ? null : description);
        notice.setEstimatedCost(Double.parseDouble(estimatedCostStr));
        notice.setEmdAmount(emdAmountStr.isEmpty() ? null : Double.parseDouble(emdAmountStr));
        notice.setStartDate(startDate);
        notice.setEndDate(endDate);
        notice.setWorkLocation(workLocation.isEmpty() ? null : workLocation);

        String token = AdminSession.getToken(this);
        btnSave.setEnabled(false);
        btnSave.setText("Saving...");

        Call<ETenderNotice> call = (editId != -1)
                ? ETenderRetrofitClient.getApiService().updateNotice(token, editId, notice)
                : ETenderRetrofitClient.getApiService().createNotice(token, notice);

        call.enqueue(new Callback<ETenderNotice>() {
            @Override
            public void onResponse(Call<ETenderNotice> call, Response<ETenderNotice> response) {
                btnSave.setEnabled(true);
                btnSave.setText(getString(R.string.save));
                if (response.isSuccessful()) {
                    Toast.makeText(ETenderNoticeFormActivity.this, "Saved successfully.", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Toast.makeText(ETenderNoticeFormActivity.this, "Failed to save.", Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ETenderNotice> call, Throwable t) {
                btnSave.setEnabled(true);
                btnSave.setText(getString(R.string.save));
                Toast.makeText(ETenderNoticeFormActivity.this, "Server connection failed.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private String textOf(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}
