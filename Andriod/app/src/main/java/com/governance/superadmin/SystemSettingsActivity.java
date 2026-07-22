package com.governance.superadmin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.governance.R;
import com.governance.activity.LoginActivity;
import com.governance.api.RetrofitClient;
import com.governance.etender.api.AdminSession;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

public class SystemSettingsActivity extends AppCompatActivity {

    private TextView tvName, tvEmail, tvRole;
    private ImageView ivPhoto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_system_settings);

        tvName  = findViewById(R.id.tvProfileName);
        tvEmail = findViewById(R.id.tvProfileEmail);
        tvRole  = findViewById(R.id.tvProfileRole);
        ivPhoto = findViewById(R.id.ivProfilePhoto);

        displayProfile();

        String role = AdminSession.getRole(this);
        boolean isAdminRole = "Super Admin".equalsIgnoreCase(role)
                || "Admin / Municipal Officer".equalsIgnoreCase(role);

        MaterialCardView cardUserApproval = findViewById(R.id.cardUserApproval);
        if (isAdminRole) {
            cardUserApproval.setVisibility(android.view.View.VISIBLE);
            cardUserApproval.setOnClickListener(v ->
                    startActivity(new Intent(this, UserManagementActivity.class)));
        } else {
            cardUserApproval.setVisibility(android.view.View.GONE);
        }

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        findViewById(R.id.cardEditProfile).setOnClickListener(v ->
                startActivity(new Intent(this, com.governance.activity.EditProfileActivity.class)));

        MaterialButton btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(v -> {
            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle(getString(R.string.logout))
                    .setMessage(getString(R.string.logout_confirm_msg))
                    .setPositiveButton(getString(R.string.logout), (dialog, which) -> {
                        getSharedPreferences("evoting_prefs", MODE_PRIVATE).edit().clear().apply();
                        AdminSession.clear(this);
                        Intent intent = new Intent(this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton(getString(R.string.cancel), null)
                    .show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reflect any photo/name/email changes made in EditProfileActivity
        displayProfile();
    }

    private void displayProfile() {
        tvName.setText(AdminSession.getName(this));
        tvEmail.setText(AdminSession.getEmail(this));
        tvRole.setText(AdminSession.getRole(this));

        String photoUrl = AdminSession.getPhotoUrl(this);
        if (photoUrl != null && !photoUrl.isEmpty()) {
            String base = RetrofitClient.BASE_URL;
            String fullUrl = photoUrl.startsWith("http") ? photoUrl
                    : base + (photoUrl.startsWith("/") ? photoUrl.substring(1) : photoUrl);

            ivPhoto.setPadding(0, 0, 0, 0);
            Glide.with(this)
                    .load(fullUrl)
                    .override(300, 300)
                    .circleCrop()
                    .skipMemoryCache(true)
                    .diskCacheStrategy(com.bumptech.glide.load.engine.DiskCacheStrategy.NONE)
                    .placeholder(R.drawable.ic_user)
                    .listener(new com.bumptech.glide.request.RequestListener<android.graphics.drawable.Drawable>() {
                        @Override
                        public boolean onLoadFailed(com.bumptech.glide.load.engine.GlideException e, Object model,
                                                     com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable> target,
                                                     boolean isFirstResource) {
                            ivPhoto.setImageTintList(android.content.res.ColorStateList.valueOf(
                                    androidx.core.content.ContextCompat.getColor(SystemSettingsActivity.this, R.color.white)));
                            ivPhoto.setPadding(20, 20, 20, 20);
                            return false;
                        }

                        @Override
                        public boolean onResourceReady(android.graphics.drawable.Drawable resource, Object model,
                                                        com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable> target,
                                                        com.bumptech.glide.load.DataSource dataSource, boolean isFirstResource) {
                            ivPhoto.setImageTintList(null);
                            return false;
                        }
                    })
                    .error(R.drawable.ic_user)
                    .into(ivPhoto);
        } else {
            ivPhoto.setImageTintList(android.content.res.ColorStateList.valueOf(
                    androidx.core.content.ContextCompat.getColor(this, R.color.white)));
            ivPhoto.setImageResource(R.drawable.ic_user);
        }
    }
}
