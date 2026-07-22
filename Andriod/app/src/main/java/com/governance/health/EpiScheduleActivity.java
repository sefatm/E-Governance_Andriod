package com.governance.health;

import android.Manifest;
import android.app.DownloadManager;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.governance.R;
import com.governance.health.adapter.VaccinationAdapter;
import com.governance.health.api.HealthRetrofitClient;
import com.governance.health.model.EpiChild;
import com.governance.health.model.EpiVaccinationItem;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EpiScheduleActivity extends AppCompatActivity {

    private TextInputEditText etCardNo;
    private MaterialButton btnSearch, btnDownload;
    private View cardChildInfo, cardPendingNotice, tvNotFound;
    private TextView tvChildName, tvCardNo, tvStatus, tvDob, tvGender, tvFatherName, tvMotherName, tvScheduleTitle;
    private RecyclerView rvSchedule;

    private EpiChild currentChild;
    private static final int STORAGE_PERMISSION_REQUEST_CODE = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_epi_schedule);

        etCardNo          = findViewById(R.id.etCardNo);
        btnSearch         = findViewById(R.id.btnSearch);
        btnDownload       = findViewById(R.id.btnDownload);
        cardChildInfo     = findViewById(R.id.cardChildInfo);
        cardPendingNotice = findViewById(R.id.cardPendingNotice);
        tvNotFound        = findViewById(R.id.tvNotFound);
        tvChildName       = findViewById(R.id.tvChildName);
        tvCardNo          = findViewById(R.id.tvCardNo);
        tvStatus          = findViewById(R.id.tvStatus);
        tvDob             = findViewById(R.id.tvDob);
        tvGender          = findViewById(R.id.tvGender);
        tvFatherName      = findViewById(R.id.tvFatherName);
        tvMotherName      = findViewById(R.id.tvMotherName);
        tvScheduleTitle   = findViewById(R.id.tvScheduleTitle);
        rvSchedule        = findViewById(R.id.rvSchedule);

        rvSchedule.setLayoutManager(new LinearLayoutManager(this));

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());
        btnSearch.setOnClickListener(v -> search());
        btnDownload.setOnClickListener(v -> downloadCard());
    }

    private void search() {
        String cardNo = etCardNo.getText() != null ? etCardNo.getText().toString().trim() : "";
        if (cardNo.isEmpty()) { etCardNo.setError("Required"); return; }

        cardChildInfo.setVisibility(View.GONE);
        cardPendingNotice.setVisibility(View.GONE);
        tvNotFound.setVisibility(View.GONE);
        tvScheduleTitle.setVisibility(View.GONE);
        rvSchedule.setAdapter(null);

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

                    if ("Approved".equalsIgnoreCase(currentChild.getStatus())) {
                        loadSchedule(currentChild.getId());
                    } else {
                        cardPendingNotice.setVisibility(View.VISIBLE);
                    }
                } else {
                    tvNotFound.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<EpiChild> call, Throwable t) {
                btnSearch.setEnabled(true);
                btnSearch.setText("Search");
                Toast.makeText(EpiScheduleActivity.this, "Server connection failed.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showChildInfo(EpiChild child) {
        tvChildName.setText(child.getChildName() != null ? child.getChildName() : "-");
        tvCardNo.setText(getString(R.string.card_number_label, (child.getCardNo() != null ? child.getCardNo() : "-")));
        tvDob.setText(child.getDateOfBirth() != null ? child.getDateOfBirth() : "-");
        tvGender.setText(child.getGender() != null ? child.getGender() : "-");
        tvFatherName.setText(child.getFatherName() != null ? child.getFatherName() : "-");
        tvMotherName.setText(child.getMotherName() != null ? child.getMotherName() : "-");

        String status = child.getStatus() != null ? child.getStatus() : "Pending";
        if ("Approved".equalsIgnoreCase(status)) {
            tvStatus.setText("Approved");
            tvStatus.setTextColor(getResources().getColor(R.color.success_green));
            tvStatus.setBackgroundResource(R.drawable.bg_badge_active);
            btnDownload.setVisibility(View.VISIBLE);
        } else {
            tvStatus.setText("Pending");
            tvStatus.setTextColor(getResources().getColor(R.color.warning_orange));
            tvStatus.setBackgroundResource(R.drawable.bg_badge_pending);
            btnDownload.setVisibility(View.GONE);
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
                    rvSchedule.setAdapter(new VaccinationAdapter(items));
                }
            }

            @Override
            public void onFailure(Call<List<EpiVaccinationItem>> call, Throwable t) {
                Toast.makeText(EpiScheduleActivity.this, "Failed to load schedule.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void downloadCard() {
        if (currentChild == null || currentChild.getId() == null) return;

        // API 23–28: DownloadManager.setDestinationInExternalPublicDir() এর জন্য
        // WRITE_EXTERNAL_STORAGE runtime permission লাগে। API 29+ এ লাগে না (scoped storage
        // exemption সবসময়ই ছিল DownloadManager-এর জন্য)। permission না থাকলে SecurityException
        // ছুঁড়ত, যা generic "ডাউনলোড করতে সমস্যা হয়েছে" toast হয়ে দেখা যেত।
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                && Build.VERSION.SDK_INT <= Build.VERSION_CODES.P
                && ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                    STORAGE_PERMISSION_REQUEST_CODE);
            return;
        }

        startDownload();
    }

    private void startDownload() {
        String url = HealthRetrofitClient.BASE_URL + "api/epi/generate-pdf/" + currentChild.getId();
        String fileName = "EPI-Card-" + (currentChild.getCardNo() != null ? currentChild.getCardNo() : currentChild.getId()) + ".pdf";

        try {
            DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
            request.setTitle(fileName);
            request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            request.setDestinationInExternalPublicDir(android.os.Environment.DIRECTORY_DOWNLOADS, fileName);
            request.allowScanningByMediaScanner();

            DownloadManager dm = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
            if (dm != null) {
                dm.enqueue(request);
                Toast.makeText(this, "Download started. Check Downloads folder.", Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Failed to download.", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == STORAGE_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startDownload();
            } else {
                Toast.makeText(this, "Storage permission is required to download PDF.", Toast.LENGTH_LONG).show();
            }
        }
    }
}
