package com.governance.health.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.governance.R;
import com.governance.etender.api.AdminSession;
import com.governance.health.admin.adapter.AdminVaccinationAdapter;
import com.governance.health.api.HealthRetrofitClient;
import com.governance.health.model.EpiChild;
import com.governance.health.model.EpiVaccinationItem;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EpiVaccinateActivity extends AppCompatActivity {

    private TextInputEditText etCardNo;
    private MaterialButton btnSearch;
    private View layoutSearch, cardChildInfo, cardPendingNotice, tvNotFound;
    private TextView tvChildName, tvCardNo, tvMeta, tvStatus, tvScheduleTitle;
    private RecyclerView rvSchedule;

    private EpiChild currentChild;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_epi_vaccinate);

        etCardNo          = findViewById(R.id.etCardNo);
        btnSearch         = findViewById(R.id.btnSearch);
        layoutSearch      = findViewById(R.id.layoutSearch);
        cardChildInfo     = findViewById(R.id.cardChildInfo);
        cardPendingNotice = findViewById(R.id.cardPendingNotice);
        tvNotFound        = findViewById(R.id.tvNotFound);
        tvChildName       = findViewById(R.id.tvChildName);
        tvCardNo          = findViewById(R.id.tvCardNo);
        tvMeta            = findViewById(R.id.tvMeta);
        tvStatus          = findViewById(R.id.tvStatus);
        tvScheduleTitle   = findViewById(R.id.tvScheduleTitle);
        rvSchedule        = findViewById(R.id.rvSchedule);

        rvSchedule.setLayoutManager(new LinearLayoutManager(this));

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());
        btnSearch.setOnClickListener(v -> searchByCard());

        int childId = getIntent().getIntExtra("child_id", -1);
        if (childId != -1) {
            layoutSearch.setVisibility(View.GONE);
            loadChildById(childId);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!AdminSession.isLoggedIn(this)) {
            finish();
        }
    }

    private void searchByCard() {
        String cardNo = etCardNo.getText() != null ? etCardNo.getText().toString().trim() : "";
        if (cardNo.isEmpty()) { etCardNo.setError("Required"); return; }

        resetResultViews();

        btnSearch.setEnabled(false);
        btnSearch.setText("Searching...");

        HealthRetrofitClient.getApiService().checkByCard(cardNo).enqueue(new Callback<EpiChild>() {
            @Override
            public void onResponse(Call<EpiChild> call, Response<EpiChild> response) {
                btnSearch.setEnabled(true);
                btnSearch.setText("Search");

                if (response.isSuccessful() && response.body() != null) {
                    currentChild = response.body();
                    showChildInfo(currentChild);
                    if (currentChild.getId() != null && "Approved".equalsIgnoreCase(currentChild.getStatus())) {
                        loadSchedule(currentChild.getId());
                    }
                } else {
                    tvNotFound.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<EpiChild> call, Throwable t) {
                btnSearch.setEnabled(true);
                btnSearch.setText("Search");
                Toast.makeText(EpiVaccinateActivity.this, "Server connection failed.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadChildById(int childId) {
        HealthRetrofitClient.getApiService().getChildById(AdminSession.getToken(this), childId).enqueue(new Callback<EpiChild>() {
            @Override
            public void onResponse(Call<EpiChild> call, Response<EpiChild> response) {
                if (response.isSuccessful() && response.body() != null) {
                    currentChild = response.body();
                    showChildInfo(currentChild);
                    if (currentChild.getId() != null && "Approved".equalsIgnoreCase(currentChild.getStatus())) {
                        loadSchedule(currentChild.getId());
                    }
                } else {
                    tvNotFound.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<EpiChild> call, Throwable t) {
                Toast.makeText(EpiVaccinateActivity.this, "Server connection failed.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void resetResultViews() {
        cardChildInfo.setVisibility(View.GONE);
        cardPendingNotice.setVisibility(View.GONE);
        tvNotFound.setVisibility(View.GONE);
        tvScheduleTitle.setVisibility(View.GONE);
        rvSchedule.setAdapter(null);
    }

    private void showChildInfo(EpiChild child) {
        tvChildName.setText(child.getChildName() != null ? child.getChildName() : "-");
        tvCardNo.setText(getString(R.string.card_number_label, (child.getCardNo() != null && !child.getCardNo().isEmpty() ? child.getCardNo() : "-")));

        String dob = child.getDateOfBirth() != null ? child.getDateOfBirth() : "-";
        String father = child.getFatherName() != null ? child.getFatherName() : "-";
        tvMeta.setText(getString(R.string.birth_date_label, dob) + "  •  " + getString(R.string.father_label, father));

        String status = child.getStatus() != null ? child.getStatus() : "Pending";
        if ("Approved".equalsIgnoreCase(status)) {
            tvStatus.setText("Approved");
            tvStatus.setTextColor(getResources().getColor(R.color.success_green));
            tvStatus.setBackgroundResource(R.drawable.bg_badge_active);
            cardPendingNotice.setVisibility(View.GONE);
        } else {
            tvStatus.setText("Pending");
            tvStatus.setTextColor(getResources().getColor(R.color.warning_orange));
            tvStatus.setBackgroundResource(R.drawable.bg_badge_pending);
            cardPendingNotice.setVisibility(View.VISIBLE);
        }

        cardChildInfo.setVisibility(View.VISIBLE);
    }

    private void loadSchedule(int childId) {
        HealthRetrofitClient.getApiService().getSchedule(childId).enqueue(new Callback<List<EpiVaccinationItem>>() {
            @Override
            public void onResponse(Call<List<EpiVaccinationItem>> call, Response<List<EpiVaccinationItem>> response) {
                List<EpiVaccinationItem> items = response.isSuccessful() && response.body() != null
                        ? response.body() : new ArrayList<>();

                if (!items.isEmpty()) {
                    tvScheduleTitle.setVisibility(View.VISIBLE);
                    rvSchedule.setAdapter(new AdminVaccinationAdapter(items, new AdminVaccinationAdapter.Listener() {
                        @Override
                        public void onMarkGiven(EpiVaccinationItem item) {
                            showVaccineInputDialog(item, childId);
                        }

                        @Override
                        public void onMarkMissed(EpiVaccinationItem item) {
                            confirmMarkMissed(item, childId);
                        }
                    }));
                }
            }

            @Override
            public void onFailure(Call<List<EpiVaccinationItem>> call, Throwable t) {
                Toast.makeText(EpiVaccinateActivity.this, "Failed to load schedule.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showVaccineInputDialog(EpiVaccinationItem item, int childId) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_vaccine_input, null);

        TextInputEditText etHealthCenter = view.findViewById(R.id.etHealthCenter);
        TextInputEditText etGivenBy = view.findViewById(R.id.etGivenBy);
        TextInputEditText etBatchNo = view.findViewById(R.id.etBatchNo);
        TextInputEditText etRemarks = view.findViewById(R.id.etRemarks);

        etGivenBy.setText(AdminSession.getName(this));

        new AlertDialog.Builder(this)
                .setTitle((item.getVaccineName() != null ? item.getVaccineName() : "Vaccine") + " - Information")
                .setView(view)
                .setPositiveButton("Save", (dialog, which) -> {
                    Map<String, String> body = new HashMap<>();
                    body.put("healthCenter", textOf(etHealthCenter));
                    body.put("givenBy", textOf(etGivenBy));
                    body.put("batchNo", textOf(etBatchNo));
                    body.put("remarks", textOf(etRemarks));

                    markGiven(item.getId(), body, childId);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void markGiven(int vaccId, Map<String, String> body, int childId) {
        HealthRetrofitClient.getApiService().markGiven(AdminSession.getToken(this), vaccId, body)
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override
                    public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(EpiVaccinateActivity.this, "Vaccination info saved.", Toast.LENGTH_SHORT).show();
                            loadSchedule(childId);
                        } else {
                            Toast.makeText(EpiVaccinateActivity.this, "Failed to save.", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                        Toast.makeText(EpiVaccinateActivity.this, "Server connection failed.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void confirmMarkMissed(EpiVaccinationItem item, int childId) {
        new AlertDialog.Builder(this)
                .setTitle("Confirm Missed")
                .setMessage("Mark " + (item.getVaccineName() != null ? item.getVaccineName() : "this dose") + " as missed?")
                .setPositiveButton("Confirm", (dialog, which) ->
                        HealthRetrofitClient.getApiService().markMissed(AdminSession.getToken(this), item.getId())
                                .enqueue(new Callback<Map<String, Object>>() {
                                    @Override
                                    public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                                        if (response.isSuccessful()) {
                                            Toast.makeText(EpiVaccinateActivity.this, "Marked as missed.", Toast.LENGTH_SHORT).show();
                                            loadSchedule(childId);
                                        } else {
                                            Toast.makeText(EpiVaccinateActivity.this, "Failed to update.", Toast.LENGTH_SHORT).show();
                                        }
                                    }

                                    @Override
                                    public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                                        Toast.makeText(EpiVaccinateActivity.this, "Server connection failed.", Toast.LENGTH_SHORT).show();
                                    }
                                }))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private String textOf(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}
