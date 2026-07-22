package com.governance.familycard;

import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.governance.R;
import com.governance.familycard.api.FamilyCardRetrofitClient;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Map;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FamilyCardApplyActivity extends AppCompatActivity {

    private TextInputEditText etHolderName, etNid, etDateOfBirth, etContact, etHusbandOrFatherName,
            etAddress, etWard, etUnionName, etUpazila, etDistrict, etMembersCount, etIncomeMonthly, etOccupation;
    private MaterialCheckBox cbHasOtherCard;
    private MaterialButton btnPickPhoto, btnPickNid, btnSubmit;
    private TextView tvFilesSelected;

    private Uri photoUri, nidFileUri;

    private final ActivityResultLauncher<String> pickPhotoLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    photoUri = uri;
                    updateFilesSelectedText();
                }
            });

    private final ActivityResultLauncher<String> pickNidLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    nidFileUri = uri;
                    updateFilesSelectedText();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_familycard_apply);

        etHolderName          = findViewById(R.id.etHolderName);
        etNid                 = findViewById(R.id.etNid);
        etDateOfBirth         = findViewById(R.id.etDateOfBirth);
        etContact             = findViewById(R.id.etContact);
        etHusbandOrFatherName = findViewById(R.id.etHusbandOrFatherName);
        etAddress             = findViewById(R.id.etAddress);
        etWard                = findViewById(R.id.etWard);
        etUnionName           = findViewById(R.id.etUnionName);
        etUpazila             = findViewById(R.id.etUpazila);
        etDistrict            = findViewById(R.id.etDistrict);
        etMembersCount        = findViewById(R.id.etMembersCount);
        etIncomeMonthly       = findViewById(R.id.etIncomeMonthly);
        etOccupation          = findViewById(R.id.etOccupation);
        cbHasOtherCard        = findViewById(R.id.cbHasOtherCard);
        btnPickPhoto          = findViewById(R.id.btnPickPhoto);
        btnPickNid            = findViewById(R.id.btnPickNid);
        btnSubmit             = findViewById(R.id.btnSubmit);
        tvFilesSelected       = findViewById(R.id.tvFilesSelected);

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        btnPickPhoto.setOnClickListener(v -> pickPhotoLauncher.launch("image/*"));
        btnPickNid.setOnClickListener(v -> pickNidLauncher.launch("*/*"));

        btnSubmit.setOnClickListener(v -> submit());
    }

    private void updateFilesSelectedText() {
        StringBuilder sb = new StringBuilder();
        if (photoUri != null) sb.append("Photo selected ✓  ");
        if (nidFileUri != null) sb.append("NID file selected ✓");
        tvFilesSelected.setText(sb.toString());
    }

    private void submit() {
        String holderName = textOf(etHolderName);
        String nid = textOf(etNid);
        String dateOfBirth = textOf(etDateOfBirth);
        String contact = textOf(etContact);
        String husbandOrFatherName = textOf(etHusbandOrFatherName);
        String address = textOf(etAddress);
        String ward = textOf(etWard);
        String unionName = textOf(etUnionName);
        String upazila = textOf(etUpazila);
        String district = textOf(etDistrict);
        String membersCountStr = textOf(etMembersCount);
        String incomeMonthly = textOf(etIncomeMonthly);
        String occupation = textOf(etOccupation);
        boolean hasOtherCard = cbHasOtherCard.isChecked();

        if (holderName.isEmpty()) { etHolderName.setError("Required"); return; }
        if (nid.isEmpty()) { etNid.setError("Required"); return; }
        if (contact.isEmpty()) { etContact.setError("Required"); return; }
        if (address.isEmpty()) { etAddress.setError("Required"); return; }
        if (membersCountStr.isEmpty()) { etMembersCount.setError("Required"); return; }

        btnSubmit.setEnabled(false);
        btnSubmit.setText("Submitting...");

        RequestBody rbHolderName = textBody(holderName);
        RequestBody rbNid = textBody(nid);
        RequestBody rbDob = textBody(dateOfBirth);
        RequestBody rbContact = textBody(contact);
        RequestBody rbAddress = textBody(address);
        RequestBody rbWard = textBody(ward);
        RequestBody rbUnionName = textBody(unionName);
        RequestBody rbUpazila = textBody(upazila);
        RequestBody rbDistrict = textBody(district);
        RequestBody rbMembersCount = textBody(membersCountStr);
        RequestBody rbIncomeMonthly = textBody(incomeMonthly);
        RequestBody rbOccupation = textBody(occupation);
        RequestBody rbHusbandOrFatherName = textBody(husbandOrFatherName);
        RequestBody rbHasOtherCard = textBody(String.valueOf(hasOtherCard));

        MultipartBody.Part photoPart = filePart("photo", photoUri);
        MultipartBody.Part nidFilePart = filePart("nidFile", nidFileUri);

        FamilyCardRetrofitClient.getApiService().apply(
                rbHolderName, rbNid, rbDob, rbContact, rbAddress, rbWard, rbUnionName, rbUpazila,
                rbDistrict, rbMembersCount, rbIncomeMonthly, rbOccupation, rbHusbandOrFatherName,
                rbHasOtherCard, photoPart, nidFilePart
        ).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                btnSubmit.setEnabled(true);
                btnSubmit.setText("Submit Application");

                if (response.isSuccessful()) {
                    Toast.makeText(FamilyCardApplyActivity.this, "Application submitted successfully.", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    String msg = "Failed to submit application.";
                    if (response.errorBody() != null) {
                        try {
                            String err = response.errorBody().string();
                            if (err.contains("message")) {
                                msg = err.replaceAll(".*\"message\"\\s*:\\s*\"([^\"]*)\".*", "$1");
                            }
                        } catch (Exception ignored) { }
                    }
                    Toast.makeText(FamilyCardApplyActivity.this, msg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                btnSubmit.setEnabled(true);
                btnSubmit.setText("Submit Application");
                Toast.makeText(FamilyCardApplyActivity.this, "Server connection failed.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private RequestBody textBody(String value) {
        return RequestBody.create(value != null ? value : "", MediaType.parse("text/plain"));
    }

    private MultipartBody.Part filePart(String partName, Uri uri) {
        if (uri == null) return MultipartBody.Part.createFormData(partName, "");
        try {
            String fileName = getFileName(uri);
            File tempFile = new File(getCacheDir(), fileName);
            InputStream in = getContentResolver().openInputStream(uri);
            FileOutputStream out = new FileOutputStream(tempFile);
            byte[] buffer = new byte[4096];
            int len;
            while (in != null && (len = in.read(buffer)) != -1) {
                out.write(buffer, 0, len);
            }
            out.close();
            if (in != null) in.close();

            String mime = getContentResolver().getType(uri);
            RequestBody requestFile = RequestBody.create(tempFile, MediaType.parse(mime != null ? mime : "application/octet-stream"));
            return MultipartBody.Part.createFormData(partName, fileName, requestFile);
        } catch (Exception e) {
            return MultipartBody.Part.createFormData(partName, "");
        }
    }

    private String getFileName(Uri uri) {
        String result = "file";
        Cursor cursor = getContentResolver().query(uri, null, null, null, null);
        if (cursor != null) {
            try {
                int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (cursor.moveToFirst() && idx >= 0) {
                    result = cursor.getString(idx);
                }
            } finally {
                cursor.close();
            }
        }
        return result;
    }

    private String textOf(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}
