package com.governance.activity;

import android.content.res.ColorStateList;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.governance.R;
import com.governance.api.RetrofitClient;
import com.governance.etender.api.AdminSession;
import com.governance.model.AuthResponse;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Shared profile-edit screen used by both Admin and Citizen accounts —
 * they're the same app_user record on the backend, so one screen covers both.
 * Lets the user change their photo, name/email, and password.
 */
public class EditProfileActivity extends AppCompatActivity {

    private ImageView ivPhoto;
    private MaterialButton btnChangePhoto, btnSaveProfile, btnChangePassword;
    private TextInputEditText etName, etEmail,
            etCurrentPassword, etNewPassword, etConfirmPassword;

    private Uri pickedPhotoUri;

    private final ActivityResultLauncher<String> pickPhotoLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    pickedPhotoUri = uri;
                    ivPhoto.setImageTintList(null); // clear the placeholder's white tint — it was washing out real photos
                    Glide.with(this)
                         .load(uri)
                         .override(300, 300)
                         .circleCrop()
                         .into(ivPhoto);
                    uploadPhoto(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        ivPhoto            = findViewById(R.id.ivPhoto);
        btnChangePhoto     = findViewById(R.id.btnChangePhoto);
        btnSaveProfile     = findViewById(R.id.btnSaveProfile);
        btnChangePassword  = findViewById(R.id.btnChangePassword);
        etName             = findViewById(R.id.etName);
        etEmail            = findViewById(R.id.etEmail);
        etCurrentPassword  = findViewById(R.id.etCurrentPassword);
        etNewPassword      = findViewById(R.id.etNewPassword);
        etConfirmPassword  = findViewById(R.id.etConfirmPassword);

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        loadCurrentProfile();

        btnChangePhoto.setOnClickListener(v -> pickPhotoLauncher.launch("image/*"));
        btnSaveProfile.setOnClickListener(v -> saveProfile());
        btnChangePassword.setOnClickListener(v -> changePassword());
    }

    private void loadCurrentProfile() {
        etName.setText(AdminSession.getName(this));
        etEmail.setText(AdminSession.getEmail(this));

        String photoUrl = AdminSession.getPhotoUrl(this);
        if (photoUrl != null && !photoUrl.isEmpty()) {
            // Ensure full URL if relative path is provided (avoid a double "//" when
            // BASE_URL already ends with a slash and photoUrl starts with one)
            String fullUrl;
            if (photoUrl.startsWith("http")) {
                fullUrl = photoUrl;
            } else {
                String base = RetrofitClient.BASE_URL;
                String path = photoUrl.startsWith("/") ? photoUrl.substring(1) : photoUrl;
                fullUrl = base + path;
            }

            Glide.with(this)
                    .load(fullUrl)
                    .override(300, 300)
                    .circleCrop()
                    .skipMemoryCache(true) // a re-upload reuses the same URL; don't show a stale cached photo
                    .diskCacheStrategy(com.bumptech.glide.load.engine.DiskCacheStrategy.NONE)
                    .placeholder(R.drawable.ic_user)
                    .listener(new com.bumptech.glide.request.RequestListener<android.graphics.drawable.Drawable>() {
                        @Override
                        public boolean onLoadFailed(com.bumptech.glide.load.engine.GlideException e, Object model,
                                                     com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable> target,
                                                     boolean isFirstResource) {
                            // Fell back to the placeholder icon — keep its white tint
                            ivPhoto.setImageTintList(ColorStateList.valueOf(androidx.core.content.ContextCompat.getColor(EditProfileActivity.this, R.color.white)));
                            return false;
                        }

                        @Override
                        public boolean onResourceReady(android.graphics.drawable.Drawable resource, Object model,
                                                        com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable> target,
                                                        com.bumptech.glide.load.DataSource dataSource, boolean isFirstResource) {
                            // Real photo loaded — must not be tinted
                            ivPhoto.setImageTintList(null);
                            return false;
                        }
                    })
                    .error(R.drawable.ic_user)
                    .into(ivPhoto);
        } else {
            // No photo set — show the generic user icon with its white tint
            ivPhoto.setImageTintList(ColorStateList.valueOf(androidx.core.content.ContextCompat.getColor(this, R.color.white)));
            ivPhoto.setImageResource(R.drawable.ic_user);
        }
    }

    // ── Save name / email ───────────────────────────────────────────────────
    private void saveProfile() {
        String name  = textOf(etName);
        String email = textOf(etEmail);

        if (name.isEmpty()) {
            etName.setError("Name is required");
            return;
        }
        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Enter a valid email");
            return;
        }

        btnSaveProfile.setEnabled(false);
        btnSaveProfile.setText("Saving...");

        Map<String, Object> body = new HashMap<>();
        body.put("id", AdminSession.getId(this));
        body.put("name", name);
        body.put("email", email);

        RetrofitClient.getApiService().updateProfile(AdminSession.getToken(this), body).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                btnSaveProfile.setEnabled(true);
                btnSaveProfile.setText(getString(R.string.save));

                if (response.isSuccessful() && response.body() != null) {
                    AuthResponse updated = response.body();
                    AdminSession.updateLocalProfile(EditProfileActivity.this,
                            updated.getName(), updated.getEmail(), updated.getPhotoUrl());

                    // Keep the legacy citizen prefs (used by HubActivity's welcome text) in sync too
                    getSharedPreferences("evoting_prefs", MODE_PRIVATE).edit()
                            .putString("voter_name", updated.getName())
                            .putString("voter_email", updated.getEmail())
                            .apply();

                    Toast.makeText(EditProfileActivity.this, "Profile updated successfully.", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(EditProfileActivity.this, errorMessage(response, "Profile update failed."),
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                btnSaveProfile.setEnabled(true);
                btnSaveProfile.setText(getString(R.string.save));
                Toast.makeText(EditProfileActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    // ── Change password ──────────────────────────────────────────────────────
    private void changePassword() {
        String current = textOf(etCurrentPassword);
        String newPass = textOf(etNewPassword);
        String confirm = textOf(etConfirmPassword);

        if (current.isEmpty()) {
            etCurrentPassword.setError("Enter current password");
            return;
        }
        if (newPass.length() < 6) {
            etNewPassword.setError("New password must be at least 6 characters");
            return;
        }
        if (!newPass.equals(confirm)) {
            etConfirmPassword.setError("Passwords do not match");
            return;
        }

        btnChangePassword.setEnabled(false);
        btnChangePassword.setText("Changing...");

        Map<String, Object> body = new HashMap<>();
        body.put("id", AdminSession.getId(this));
        body.put("currentPassword", current);
        body.put("newPassword", newPass);

        RetrofitClient.getApiService().changePassword(AdminSession.getToken(this), body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                btnChangePassword.setEnabled(true);
                btnChangePassword.setText(getString(R.string.change_password));

                if (response.isSuccessful()) {
                    etCurrentPassword.setText("");
                    etNewPassword.setText("");
                    etConfirmPassword.setText("");
                    Toast.makeText(EditProfileActivity.this, "Password changed successfully.", Toast.LENGTH_SHORT).show();
                } else if (response.code() == 401) {
                    etCurrentPassword.setError("Current password is not correct");
                } else {
                    Toast.makeText(EditProfileActivity.this, errorMessage(response, "Failed to change password."),
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                btnChangePassword.setEnabled(true);
                btnChangePassword.setText(getString(R.string.change_password));
                Toast.makeText(EditProfileActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    // ── Upload photo (fires immediately after picking) ───────────────────────
    private void uploadPhoto(Uri uri) {
        try {
            RequestBody userIdBody = RequestBody.create(
                    String.valueOf(AdminSession.getId(this)), MediaType.parse("text/plain"));
            
            MultipartBody.Part filePart = filePart("file", uri);
            if (filePart == null) {
                Toast.makeText(this, "Failed to process image.", Toast.LENGTH_SHORT).show();
                return;
            }

            RetrofitClient.getApiService().uploadProfilePhoto(AdminSession.getToken(this), userIdBody, filePart)
                    .enqueue(new Callback<Map<String, Object>>() {
                        @Override
                        public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                            if (response.isSuccessful() && response.body() != null) {
                                Object photoUrl = response.body().get("photoUrl");
                                if (photoUrl != null) {
                                    AdminSession.updateLocalProfile(EditProfileActivity.this,
                                            null, null, photoUrl.toString());
                                    Toast.makeText(EditProfileActivity.this, "Photo uploaded successfully.", Toast.LENGTH_SHORT).show();
                                    // Refresh the UI with the new server URL
                                    loadCurrentProfile();
                                }
                            } else {
                                String msg = errorMessage(response, "Photo upload failed.");
                                Toast.makeText(EditProfileActivity.this, msg, Toast.LENGTH_LONG).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                            android.util.Log.e("Upload", "Failed", t);
                            Toast.makeText(EditProfileActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    // ── Helpers ────────────────────────────────────────────────────────────
    private MultipartBody.Part filePart(String partName, Uri uri) {
        if (uri == null) return null;
        try {
            String fileName = getFileName(uri);
            File tempFile = new File(getCacheDir(), "upload_" + System.currentTimeMillis() + "_" + fileName);
            
            InputStream in = getContentResolver().openInputStream(uri);
            if (in == null) return null;
            
            FileOutputStream out = new FileOutputStream(tempFile);
            byte[] buffer = new byte[4096];
            int len;
            while ((len = in.read(buffer)) != -1) {
                out.write(buffer, 0, len);
            }
            out.close();
            in.close();

            String mime = getContentResolver().getType(uri);
            if (mime == null) mime = "image/jpeg";
            
            RequestBody requestFile = RequestBody.create(tempFile, MediaType.parse(mime));
            return MultipartBody.Part.createFormData(partName, fileName, requestFile);
        } catch (Exception e) {
            android.util.Log.e("FilePart", "Error creating part", e);
            return null;
        }
    }

    private String getFileName(Uri uri) {
        String result = "photo.jpg";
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

    private String errorMessage(Response<?> response, String fallback) {
        if (response.errorBody() != null) {
            try {
                String err = response.errorBody().string();
                if (err.contains("message")) {
                    return err.replaceAll(".*\"message\"\\s*:\\s*\"([^\"]*)\".*", "$1");
                }
            } catch (Exception ignored) { }
        }
        return fallback;
    }
}
