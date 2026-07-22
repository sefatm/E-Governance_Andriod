package com.governance.familycard.admin;

import android.Manifest;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.governance.R;
import com.governance.etender.api.AdminSession;
import android.content.Intent;

import com.governance.familycard.admin.adapter.AdminFamilyCardAdapter;
import com.governance.familycard.api.FamilyCardRetrofitClient;
import com.governance.familycard.model.FamilyCard;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FamilyCardApplicationsActivity extends AppCompatActivity {

    private RecyclerView rvList;
    private SwipeRefreshLayout swipeRefresh;
    private TextView tabPending, tabApproved, tabRejected, tabAll, tvEmptyText;
    private View layoutEmpty;

    private String currentStatus = "Pending";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_familycard_applications);

        rvList       = findViewById(R.id.rvList);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        tabPending   = findViewById(R.id.tabPending);
        tabApproved  = findViewById(R.id.tabApproved);
        tabRejected  = findViewById(R.id.tabRejected);
        tabAll       = findViewById(R.id.tabAll);
        tvEmptyText  = findViewById(R.id.tvEmptyText);
        layoutEmpty  = findViewById(R.id.layoutEmpty);

        rvList.setLayoutManager(new LinearLayoutManager(this));

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        tabPending.setOnClickListener(v -> selectTab("Pending"));
        tabApproved.setOnClickListener(v -> selectTab("Approved"));
        tabRejected.setOnClickListener(v -> selectTab("Rejected"));
        tabAll.setOnClickListener(v -> selectTab("All"));

        swipeRefresh.setOnRefreshListener(this::loadApplications);

        loadApplications();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!AdminSession.isLoggedIn(this)) {
            finish();
        }
    }

    private void selectTab(String status) {
        currentStatus = status;

        resetTabStyle(tabPending);
        resetTabStyle(tabApproved);
        resetTabStyle(tabRejected);
        resetTabStyle(tabAll);

        TextView selected;
        switch (status) {
            case "Approved": selected = tabApproved; break;
            case "Rejected": selected = tabRejected; break;
            case "All": selected = tabAll; break;
            default: selected = tabPending;
        }
        selected.setBackgroundResource(R.drawable.bg_tab_selected_family);
        selected.setTextColor(getResources().getColor(R.color.module_family));
        selected.setTypeface(null, android.graphics.Typeface.BOLD);

        loadApplications();
    }

    private void resetTabStyle(TextView tab) {
        tab.setBackground(null);
        tab.setTextColor(getResources().getColor(R.color.text_secondary));
        tab.setTypeface(null, android.graphics.Typeface.NORMAL);
    }

    private void loadApplications() {
        swipeRefresh.setRefreshing(true);
        String token = AdminSession.getToken(this);

        Call<List<FamilyCard>> call = "All".equals(currentStatus)
                ? FamilyCardRetrofitClient.getApiService().getAll(token)
                : FamilyCardRetrofitClient.getApiService().getByStatus(token, currentStatus);

        call.enqueue(new Callback<List<FamilyCard>>() {
            @Override
            public void onResponse(Call<List<FamilyCard>> call, Response<List<FamilyCard>> response) {
                swipeRefresh.setRefreshing(false);
                List<FamilyCard> cards = response.isSuccessful() && response.body() != null
                        ? response.body() : new ArrayList<>();

                if (cards.isEmpty()) {
                    tvEmptyText.setText("No applications found");
                    layoutEmpty.setVisibility(View.VISIBLE);
                    rvList.setVisibility(View.GONE);
                } else {
                    layoutEmpty.setVisibility(View.GONE);
                    rvList.setVisibility(View.VISIBLE);
                    rvList.setAdapter(new AdminFamilyCardAdapter(cards, new AdminFamilyCardAdapter.Listener() {
                        @Override
                        public void onApprove(FamilyCard card) {
                            new AlertDialog.Builder(FamilyCardApplicationsActivity.this)
                                    .setTitle("Confirm Approval")
                                    .setMessage("Do you want to approve " + (card.getHolderName() != null ? card.getHolderName() : "this applicant") + "?")
                                    .setPositiveButton("Approve", (dialog, which) -> updateStatus(card.getId(), "Approved", null))
                                    .setNegativeButton("Cancel", null)
                                    .show();
                        }

                        @Override
                        public void onReject(FamilyCard card) {
                            showRejectDialog(card);
                        }

                        @Override
                        public void onDownloadPdf(FamilyCard card) {
                            downloadCardPdf(card);
                        }

                        @Override
                        public void onViewDetail(FamilyCard card) {
                            Intent intent = new Intent(FamilyCardApplicationsActivity.this, FamilyCardDetailActivity.class);
                            intent.putExtra("card_id", card.getId());
                            startActivity(intent);
                        }
                    }));
                }
            }

            @Override
            public void onFailure(Call<List<FamilyCard>> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                Toast.makeText(FamilyCardApplicationsActivity.this, "Failed to load data.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showRejectDialog(FamilyCard card) {
        Context context = this;
        EditText input = new EditText(context);
        input.setHint("Enter reason for rejection");
        input.setPadding(40, 24, 40, 24);

        new AlertDialog.Builder(context)
                .setTitle("Reject Application")
                .setMessage("Enter reason for rejecting application of " + (card.getHolderName() != null ? card.getHolderName() : "this applicant") + ":")
                .setView(input)
                .setPositiveButton("Reject", (dialog, which) -> {
                    String reason = input.getText() != null ? input.getText().toString().trim() : "";
                    updateStatus(card.getId(), "Rejected", reason.isEmpty() ? "No reason provided" : reason);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void updateStatus(int id, String status, String rejectionReason) {
        Map<String, String> body = new HashMap<>();
        body.put("status", status);
        if ("Approved".equals(status)) {
            body.put("approvedBy", AdminSession.getName(this));
        } else if (rejectionReason != null) {
            body.put("rejectionReason", rejectionReason);
        }

        FamilyCardRetrofitClient.getApiService()
                .updateStatus(AdminSession.getToken(this), id, body)
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override
                    public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(FamilyCardApplicationsActivity.this, "Status updated.", Toast.LENGTH_SHORT).show();
                            loadApplications();
                        } else {
                            Toast.makeText(FamilyCardApplicationsActivity.this, "Update failed.", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                        Toast.makeText(FamilyCardApplicationsActivity.this, "Server connection failed.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private static final int STORAGE_PERMISSION_REQUEST_CODE = 2001;
    private FamilyCard pendingDownloadCard;

    private void downloadCardPdf(FamilyCard card) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                && Build.VERSION.SDK_INT <= Build.VERSION_CODES.P
                && ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        != PackageManager.PERMISSION_GRANTED) {
            pendingDownloadCard = card;
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                    STORAGE_PERMISSION_REQUEST_CODE);
            return;
        }

        String cardNo = card.getCardNo() != null ? card.getCardNo() : String.valueOf(card.getId());
        String fileName = "FamilyCard_" + cardNo + ".pdf";

        Toast.makeText(this, "Downloading...", Toast.LENGTH_SHORT).show();

        FamilyCardRetrofitClient.getApiService()
                .downloadCardPdf(AdminSession.getToken(this), card.getId())
                .enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, retrofit2.Response<ResponseBody> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            boolean saved = saveToDownloads(response.body(), fileName);
                            Toast.makeText(FamilyCardApplicationsActivity.this,
                                    saved ? "Download complete — Check your Downloads folder."
                                          : "Failed to save file.",
                                    Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(FamilyCardApplicationsActivity.this,
                                    "Download failed.", Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                        Toast.makeText(FamilyCardApplicationsActivity.this,
                                "Server connection failed.", Toast.LENGTH_LONG).show();
                    }
                });
    }

    /** Uses MediaStore on API 29+ (Scoped Storage) and direct file IO below that. */
    private boolean saveToDownloads(ResponseBody body, String fileName) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
                values.put(MediaStore.Downloads.MIME_TYPE, "application/pdf");
                values.put(MediaStore.Downloads.IS_PENDING, 1);

                android.net.Uri uri = getContentResolver()
                        .insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri == null) return false;

                try (OutputStream out = getContentResolver().openOutputStream(uri);
                     InputStream in = body.byteStream()) {
                    if (out == null) return false;
                    copyStream(in, out);
                }

                values.clear();
                values.put(MediaStore.Downloads.IS_PENDING, 0);
                getContentResolver().update(uri, values, null, null);
                return true;
            } else {
                File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
                if (!downloadsDir.exists()) downloadsDir.mkdirs();
                File outFile = new File(downloadsDir, fileName);

                try (InputStream in = body.byteStream();
                     FileOutputStream out = new FileOutputStream(outFile)) {
                    copyStream(in, out);
                }

                // FileOutputStream দিয়ে লেখা ফাইল DownloadManager-এর database-এ স্বয়ংক্রিয়ভাবে
                // যুক্ত হয় না, তাই system-এর "Downloads" app-এ দেখা যায় না। নিজে যুক্ত করে দিচ্ছি।
                android.app.DownloadManager dm =
                        (android.app.DownloadManager) getSystemService(DOWNLOAD_SERVICE);
                if (dm != null) {
                    dm.addCompletedDownload(fileName, fileName, true,
                            "application/pdf", outFile.getAbsolutePath(), outFile.length(), true);
                }
                return true;
            }
        } catch (IOException e) {
            return false;
        }
    }

    private void copyStream(InputStream in, OutputStream out) throws IOException {
        byte[] buffer = new byte[8192];
        int len;
        while ((len = in.read(buffer)) != -1) {
            out.write(buffer, 0, len);
        }
        out.flush();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == STORAGE_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED
                    && pendingDownloadCard != null) {
                downloadCardPdf(pendingDownloadCard);
            } else {
                Toast.makeText(this, "Storage permission is required to download PDF.", Toast.LENGTH_LONG).show();
            }
            pendingDownloadCard = null;
        }
    }
}
