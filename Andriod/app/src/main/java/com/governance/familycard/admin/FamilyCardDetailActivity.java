package com.governance.familycard.admin;

import android.Manifest;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.governance.R;
import com.governance.etender.api.AdminSession;
import com.governance.familycard.api.FamilyCardRetrofitClient;
import com.governance.familycard.model.FamilyCard;
import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FamilyCardDetailActivity extends AppCompatActivity {

    private TextView tvHolderName, tvCardNo, tvNid, tvDob, tvContact, tvAddress,
            tvWard, tvUnion, tvUpazila, tvDistrict, tvMembers, tvIncome,
            tvOccupation, tvFatherHusband, tvOtherCard, tvStatus, tvApprovedBy, tvCreatedAt;
    private ImageView ivPhoto;
    private MaterialButton btnApprove, btnReject, btnDownload;
    private View layoutActions;

    private int cardId = -1;
    private FamilyCard currentCard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_familycard_detail);

        cardId = getIntent().getIntExtra("card_id", -1);

        tvHolderName   = findViewById(R.id.tvHolderName);
        tvCardNo       = findViewById(R.id.tvCardNo);
        tvNid          = findViewById(R.id.tvNid);
        tvDob          = findViewById(R.id.tvDob);
        tvContact      = findViewById(R.id.tvContact);
        tvAddress      = findViewById(R.id.tvAddress);
        tvWard         = findViewById(R.id.tvWard);
        tvUnion        = findViewById(R.id.tvUnion);
        tvUpazila      = findViewById(R.id.tvUpazila);
        tvDistrict     = findViewById(R.id.tvDistrict);
        tvMembers      = findViewById(R.id.tvMembers);
        tvIncome       = findViewById(R.id.tvIncome);
        tvOccupation   = findViewById(R.id.tvOccupation);
        tvFatherHusband = findViewById(R.id.tvFatherHusband);
        tvOtherCard    = findViewById(R.id.tvOtherCard);
        tvStatus       = findViewById(R.id.tvStatus);
        tvApprovedBy   = findViewById(R.id.tvApprovedBy);
        tvCreatedAt    = findViewById(R.id.tvCreatedAt);
        ivPhoto        = findViewById(R.id.ivPhoto);
        btnApprove     = findViewById(R.id.btnApprove);
        btnReject      = findViewById(R.id.btnReject);
        btnDownload    = findViewById(R.id.btnDownload);
        layoutActions  = findViewById(R.id.layoutActions);

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        btnApprove.setOnClickListener(v -> updateStatus("Approved", null));
        btnReject.setOnClickListener(v -> showRejectDialog());
        btnDownload.setOnClickListener(v -> downloadCard());

        if (cardId != -1) loadCard();
    }

    private void loadCard() {
        String token = AdminSession.getToken(this);
        FamilyCardRetrofitClient.getApiService().getAll(token)
                .enqueue(new Callback<java.util.List<FamilyCard>>() {
                    @Override
                    public void onResponse(Call<java.util.List<FamilyCard>> call,
                                           Response<java.util.List<FamilyCard>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            for (FamilyCard c : response.body()) {
                                if (c.getId() == cardId) { bindCard(c); break; }
                            }
                        }
                    }
                    @Override
                    public void onFailure(Call<java.util.List<FamilyCard>> call, Throwable t) {
                        Toast.makeText(FamilyCardDetailActivity.this, "Failed to load data.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void bindCard(FamilyCard c) {
        currentCard = c;
        tvHolderName.setText(safe(c.getHolderName()));
        tvCardNo.setText("Card Number: " + safe(c.getCardNo()));
        tvNid.setText("NID: " + safe(c.getNid()));
        tvDob.setText("Birth Date: " + safe(c.getDateOfBirth()));
        tvContact.setText("Mobile: " + safe(c.getContact()));
        tvAddress.setText(safe(c.getAddress()));
        tvWard.setText("Ward: " + safe(c.getWard()));
        tvUnion.setText("Union: " + safe(c.getUnionName()));
        tvUpazila.setText("Upazila: " + safe(c.getUpazila()));
        tvDistrict.setText("District: " + safe(c.getDistrict()));
        tvMembers.setText("Family Members: " + c.getMembersCount());
        tvIncome.setText("Monthly Income: " + safe(c.getIncomeMonthly()));
        tvOccupation.setText("Occupation: " + safe(c.getOccupation()));
        tvFatherHusband.setText("Father/Husband: " + safe(c.getHusbandOrFatherName()));
        tvOtherCard.setText("Other Govt Cards: " + (c.isHasOtherCard() ? "Yes" : "No"));
        tvStatus.setText(safe(c.getStatus()));
        tvApprovedBy.setText("Approved By: " + safe(c.getApprovedBy()));
        tvCreatedAt.setText("Applied At: " + safe(c.getCreatedAt()));

        // Color for status
        String status = safe(c.getStatus());
        int color;
        if ("Approved".equalsIgnoreCase(status)) color = 0xFF1D9E75;
        else if ("Rejected".equalsIgnoreCase(status)) color = 0xFFE24B4A;
        else color = 0xFFEF9F27;
        tvStatus.setTextColor(color);

        // Photo
        if (c.getPhotoUrl() != null && !c.getPhotoUrl().isEmpty()) {
            Glide.with(this)
                    .load(c.getPhotoUrl())
                    .override(400, 400) // Downsample large photos
                    .circleCrop()
                    .placeholder(R.drawable.ic_user)
                    .into(ivPhoto);
        }

        // Action buttons only for PENDING
        boolean isPending = "Pending".equalsIgnoreCase(status) || status.isEmpty();
        layoutActions.setVisibility(isPending ? View.VISIBLE : View.GONE);

        // Download always visible for approved
        btnDownload.setVisibility("Approved".equalsIgnoreCase(status) ? View.VISIBLE : View.GONE);
    }

    private void updateStatus(String status, String reason) {
        if (currentCard == null) return;
        String token = AdminSession.getToken(this);
        Map<String, String> body = new HashMap<>();
        body.put("status", status);
        if (reason != null) body.put("rejectionReason", reason);

        FamilyCardRetrofitClient.getApiService()
                .updateStatus(token, currentCard.getId(), body)
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override
                    public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> r) {
                        String msg = "Approved".equals(status) ? "Approved successfully." : "Rejected successfully.";
                        Toast.makeText(FamilyCardDetailActivity.this, msg, Toast.LENGTH_SHORT).show();
                        finish();
                    }
                    @Override
                    public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                        Toast.makeText(FamilyCardDetailActivity.this, "Something went wrong.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void showRejectDialog() {
        android.widget.EditText etReason = new android.widget.EditText(this);
        etReason.setHint("Enter reason for rejection");
        new AlertDialog.Builder(this)
                .setTitle("Rejection Reason")
                .setView(etReason)
                .setPositiveButton("Reject", (d, w) -> {
                    String reason = etReason.getText().toString().trim();
                    if (reason.isEmpty()) {
                        Toast.makeText(this, "Reason is required.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    updateStatus("Rejected", reason);
                })
                .setNegativeButton("Cancel", null).show();
    }

    private static final int STORAGE_PERMISSION_REQUEST_CODE = 2002;

    private void downloadCard() {
        if (currentCard == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                && Build.VERSION.SDK_INT <= Build.VERSION_CODES.P
                && ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                    STORAGE_PERMISSION_REQUEST_CODE);
            return;
        }

        btnDownload.setEnabled(false);
        btnDownload.setText("Downloading...");

        com.governance.familycard.api.FamilyCardRetrofitClient.getApiService()
                .downloadCardPdf(com.governance.etender.api.AdminSession.getToken(this), currentCard.getId())
                .enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                        btnDownload.setEnabled(true);
                        btnDownload.setText("Download Card PDF");

                        if (response.isSuccessful() && response.body() != null) {
                            String fileName = "FamilyCard_" + safe(currentCard.getCardNo()) + ".pdf";
                            boolean saved = saveToDownloads(response.body(), fileName);
                            Toast.makeText(FamilyCardDetailActivity.this,
                                    saved ? "Download complete — Check your Downloads folder."
                                          : "Failed to save file.",
                                    Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(FamilyCardDetailActivity.this,
                                    "Download failed.", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ResponseBody> call, Throwable t) {
                        btnDownload.setEnabled(true);
                        btnDownload.setText("Download Card PDF");
                        Toast.makeText(FamilyCardDetailActivity.this,
                                "Server connection failed.", Toast.LENGTH_LONG).show();
                    }
                });
    }

    /**
     * Writes the PDF response body to the public Downloads folder.
     * Uses MediaStore on API 29+ (Scoped Storage) and direct file IO below that.
     */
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

    private String safe(String s) { return s != null ? s : "-"; }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == STORAGE_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                downloadCard();
            } else {
                Toast.makeText(this, "Storage permission is required to download PDF.", Toast.LENGTH_LONG).show();
            }
        }
    }
}
