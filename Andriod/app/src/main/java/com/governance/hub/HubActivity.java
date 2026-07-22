package com.governance.hub;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.governance.R;
import com.governance.api.RetrofitClient;
import com.governance.etender.ETenderHomeActivity;
import com.governance.etender.admin.ETenderAdminDashboardActivity;
import com.governance.etender.api.AdminSession;
import com.governance.familycard.FamilyCardHomeActivity;
import com.governance.familycard.admin.FamilyCardAdminDashboardActivity;
import com.governance.health.HealthHomeActivity;
import com.governance.health.admin.HealthAdminDashboardActivity;
import com.governance.superadmin.SystemSettingsActivity;
import com.governance.superadmin.UserManagementActivity;
import com.google.android.material.card.MaterialCardView;

public class HubActivity extends AppCompatActivity {

    private static final String ROLE_SUPER      = "Super Admin";
    private static final String ROLE_ADMIN      = "Admin / Municipal Officer";
    private static final String ROLE_DEPT       = "Department Officer";
    private static final String ROLE_PROJECT    = "Project Officer";
    private static final String ROLE_HEALTH     = "Health / Sanitation Officer";
    private static final String ROLE_ACCOUNTANT = "Auditor / Accountant";
    private static final String ROLE_ELECTION   = "ElectionOfficer";

    private String userRole = "";
    private ImageView ivHubProfileIcon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hub);

        userRole = AdminSession.getRole(this);
        if (userRole == null) userRole = "";

        // ── Welcome header ─────────────────────────────────────────────────
        SharedPreferences prefs = getSharedPreferences("evoting_prefs", MODE_PRIVATE);
        String userName = AdminSession.getName(this);
        if (userName == null || userName.isEmpty()) {
            userName = prefs.getString("voter_name", getString(R.string.citizen));
        }
        ((TextView) findViewById(R.id.tvUserName)).setText(userName);

        // Govt logo watermarks — downsized via Glide (the raw logo_govt.png
        // is 2000x2000, never load it directly). One sits inside the green
        // header, one behind the white scrollable body.
        ImageView ivHubWatermark = findViewById(R.id.ivHubWatermark);
        if (ivHubWatermark != null) {
            Glide.with(this).load(R.drawable.logo_govt).override(260, 260).into(ivHubWatermark);
        }
        ImageView ivHubHeaderWatermark = findViewById(R.id.ivHubHeaderWatermark);
        if (ivHubHeaderWatermark != null) {
            Glide.with(this).load(R.drawable.logo_govt).override(150, 150).into(ivHubHeaderWatermark);
        }

        ivHubProfileIcon = findViewById(R.id.ivHubProfileIcon);
        loadProfileIcon();

        // Role badge (only for non-citizen)
        TextView tvUserRole = findViewById(R.id.tvUserRole);
        if (!userRole.isEmpty() && !"Citizen".equalsIgnoreCase(userRole)) {
            tvUserRole.setVisibility(View.VISIBLE);
            tvUserRole.setText(userRole.toUpperCase());
        } else {
            tvUserRole.setVisibility(View.GONE);
        }

        // ── Module card subtitles (admin sees management text) ─────────────
        TextView tvETenderSub    = findViewById(R.id.tvETenderSub);
        TextView tvFamilyCardSub = findViewById(R.id.tvFamilyCardSub);
        TextView tvHealthSub     = findViewById(R.id.tvHealthSub);

        if (isFullAdmin()) {
            tvETenderSub.setText(R.string.e_tender_admin_sub);
            tvFamilyCardSub.setText(R.string.family_card_admin_sub);
            tvHealthSub.setText(R.string.health_service_admin_sub);
        } else if (ROLE_DEPT.equalsIgnoreCase(userRole) || ROLE_PROJECT.equalsIgnoreCase(userRole)) {
            tvETenderSub.setText(R.string.e_tender_admin_sub);
            tvFamilyCardSub.setText(R.string.family_card_admin_sub);
        } else if (ROLE_HEALTH.equalsIgnoreCase(userRole)) {
            tvHealthSub.setText(R.string.health_service_admin_sub);
        }

        // ── Module Cards routing ───────────────────────────────────────────
        MaterialCardView cardEVoting    = findViewById(R.id.cardEVoting);
        MaterialCardView cardETender    = findViewById(R.id.cardETender);
        MaterialCardView cardFamilyCard = findViewById(R.id.cardFamilyCard);
        MaterialCardView cardHealth     = findViewById(R.id.cardHealth);
        MaterialCardView cardSuperAdmin = findViewById(R.id.cardSuperAdmin);
        MaterialCardView cardAllApplications = findViewById(R.id.cardAllApplications);
        MaterialCardView cvSettings     = findViewById(R.id.cvSettings);

        // E-Voting → admins go to election admin dashboard, citizens vote directly
        cardEVoting.setOnClickListener(v -> {
            if (isFullAdmin() || ROLE_ELECTION.equalsIgnoreCase(userRole)) {
                startActivity(new Intent(this, com.governance.evoting.admin.ElectionAdminDashboardActivity.class));
            } else {
                startActivity(new Intent(this, com.governance.activity.ElectionListActivity.class));
            }
        });

        // E-Tender
        cardETender.setOnClickListener(v -> {
            if (isFullAdmin() || ROLE_DEPT.equalsIgnoreCase(userRole)
                    || ROLE_PROJECT.equalsIgnoreCase(userRole)
                    || ROLE_ACCOUNTANT.equalsIgnoreCase(userRole)) {
                startActivity(new Intent(this, ETenderAdminDashboardActivity.class));
            } else {
                startActivity(new Intent(this, ETenderHomeActivity.class));
            }
        });

        // Family Card / TCB
        cardFamilyCard.setOnClickListener(v -> {
            if (isFullAdmin() || ROLE_DEPT.equalsIgnoreCase(userRole)) {
                startActivity(new Intent(this, FamilyCardAdminDashboardActivity.class));
            } else {
                startActivity(new Intent(this, FamilyCardHomeActivity.class));
            }
        });

        // Health / EPI
        cardHealth.setOnClickListener(v -> {
            if (isFullAdmin() || ROLE_HEALTH.equalsIgnoreCase(userRole)) {
                startActivity(new Intent(this, HealthAdminDashboardActivity.class));
            } else {
                startActivity(new Intent(this, HealthHomeActivity.class));
            }
        });

        // Super Admin card (only visible for full admins)
        if (isFullAdmin()) {
            cardSuperAdmin.setVisibility(View.VISIBLE);
            cardSuperAdmin.setOnClickListener(v ->
                    startActivity(new Intent(this, UserManagementActivity.class)));
        } else {
            cardSuperAdmin.setVisibility(View.GONE);
        }

        // All Applications — Super Admin only (cross-module citizen application view)
        if (ROLE_SUPER.equalsIgnoreCase(userRole)) {
            cardAllApplications.setVisibility(View.VISIBLE);
            cardAllApplications.setOnClickListener(v ->
                    startActivity(new Intent(this, com.governance.superadmin.AllApplicationsActivity.class)));
        } else {
            cardAllApplications.setVisibility(View.GONE);
        }

        // Settings / Profile
        cvSettings.setOnClickListener(v ->
                startActivity(new Intent(this, SystemSettingsActivity.class)));
    }

    /** Super Admin or Admin/Municipal Officer → full access to all admin dashboards */
    private boolean isFullAdmin() {
        return ROLE_SUPER.equalsIgnoreCase(userRole)
                || ROLE_ADMIN.equalsIgnoreCase(userRole);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // In case the photo was changed from Edit Profile and we're coming back
        loadProfileIcon();
    }

    private void loadProfileIcon() {
        if (ivHubProfileIcon == null) return;

        String photoUrl = AdminSession.getPhotoUrl(this);
        if (photoUrl != null && !photoUrl.isEmpty()) {
            String base = RetrofitClient.BASE_URL;
            String fullUrl = photoUrl.startsWith("http") ? photoUrl
                    : base + (photoUrl.startsWith("/") ? photoUrl.substring(1) : photoUrl);

            Glide.with(this)
                    .load(fullUrl)
                    .override(120, 120)
                    .circleCrop()
                    .skipMemoryCache(true)
                    .diskCacheStrategy(com.bumptech.glide.load.engine.DiskCacheStrategy.NONE)
                    .placeholder(R.drawable.ic_user)
                    .listener(new com.bumptech.glide.request.RequestListener<android.graphics.drawable.Drawable>() {
                        @Override
                        public boolean onLoadFailed(com.bumptech.glide.load.engine.GlideException e, Object model,
                                                     com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable> target,
                                                     boolean isFirstResource) {
                            ivHubProfileIcon.setPadding(10, 10, 10, 10);
                            return false;
                        }

                        @Override
                        public boolean onResourceReady(android.graphics.drawable.Drawable resource, Object model,
                                                        com.bumptech.glide.request.target.Target<android.graphics.drawable.Drawable> target,
                                                        com.bumptech.glide.load.DataSource dataSource, boolean isFirstResource) {
                            ivHubProfileIcon.setPadding(0, 0, 0, 0);
                            return false;
                        }
                    })
                    .error(R.drawable.ic_user)
                    .into(ivHubProfileIcon);
        } else {
            ivHubProfileIcon.setPadding(10, 10, 10, 10);
            ivHubProfileIcon.setImageResource(R.drawable.ic_user);
        }
    }
}
