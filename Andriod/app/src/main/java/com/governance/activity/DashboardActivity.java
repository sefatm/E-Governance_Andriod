// ══════════════════════════════════════════════════════════════════════════════
// DashboardActivity.java
// ══════════════════════════════════════════════════════════════════════════════
package com.governance.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.governance.R;
import com.google.android.material.card.MaterialCardView;

public class DashboardActivity extends AppCompatActivity {

    private TextView tvUserName, tvUserRole;
    private MaterialCardView cardVoting, cardTender, cardFamily, cardHealth;
    private int voterId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        SharedPreferences prefs = getSharedPreferences("evoting_prefs", MODE_PRIVATE);
        voterId = prefs.getInt("voter_id", 0);
        String voterName = prefs.getString("voter_name", "Voter");
        String voterRole = prefs.getString("voter_role", "CITIZEN");

        tvUserName       = findViewById(R.id.tvUserName);
        tvUserRole       = findViewById(R.id.tvUserRole);
        
        cardVoting       = findViewById(R.id.cardVoting);
        cardTender       = findViewById(R.id.cardTender);
        cardFamily       = findViewById(R.id.cardFamily);
        cardHealth       = findViewById(R.id.cardHealth);
        
        ImageView ivWatermark = findViewById(R.id.ivGovtWatermark);
        ImageView ivSmallLogo = findViewById(R.id.ivSmallGovtLogo);
        
        Glide.with(this)
             .load(R.drawable.logo_govt)
             .override(400, 400) // Downsample to avoid "Canvas: trying to draw too large bitmap" crash
             .into(ivWatermark);

        Glide.with(this)
             .load(R.drawable.logo_govt)
             .override(120, 120)
             .into(ivSmallLogo);
        
        tvUserName.setText(voterName);
        tvUserRole.setText(voterRole);

        cardVoting.setOnClickListener(v -> {
            if (isAdminOrCitizen(voterRole) || "ElectionOfficer".equalsIgnoreCase(voterRole)) {
                startActivity(new Intent(this, ElectionListActivity.class));
            } else {
                Toast.makeText(this, "Access denied. Only Citizens and E-Voting Admins can access this.", Toast.LENGTH_SHORT).show();
            }
        });

        cardTender.setOnClickListener(v -> {
            if (isAdminOrCitizen(voterRole)) {
                try {
                    Class<?> cls = Class.forName("com.governance.etender.ETenderHomeActivity");
                    startActivity(new Intent(this, cls));
                } catch (ClassNotFoundException e) {
                    Toast.makeText(this, "E-Tender module not found", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Access denied. E-Tender module is restricted.", Toast.LENGTH_SHORT).show();
            }
        });

        cardFamily.setOnClickListener(v -> {
            // Open to all logged-in users (Citizen apply/check, Admin manage)
            try {
                Class<?> cls = Class.forName("com.governance.familycard.FamilyCardHomeActivity");
                startActivity(new Intent(this, cls));
            } catch (ClassNotFoundException e) {
                Toast.makeText(this, "Family Card module not found", Toast.LENGTH_SHORT).show();
            }
        });

        cardHealth.setOnClickListener(v -> {
            if (isAdminOrCitizen(voterRole) || "Health / Sanitation Officer".equalsIgnoreCase(voterRole)) {
                try {
                    Class<?> cls = Class.forName("com.governance.health.HealthHomeActivity");
                    startActivity(new Intent(this, cls));
                } catch (ClassNotFoundException e) {
                    Toast.makeText(this, "Health module not found", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Access denied. Health module is restricted.", Toast.LENGTH_SHORT).show();
            }
        });

        findViewById(R.id.cvProfile).setOnClickListener(v -> showLogoutDialog());
    }

    /**
     * Super Admin & Admin/Municipal Officer have full access to every module
     * (matches backend SecurityConfig: SUPER/ADMIN roles can manage all modules).
     * Citizens get access for self-service screens within each module.
     */
    private boolean isAdminOrCitizen(String role) {
        return "Super Admin".equalsIgnoreCase(role)
                || "Admin / Municipal Officer".equalsIgnoreCase(role)
                || "Citizen".equalsIgnoreCase(role)
                // legacy role labels kept for backward compatibility
                || "CITIZEN".equals(role);
    }

    private void showLogoutDialog() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    getSharedPreferences("evoting_prefs", MODE_PRIVATE).edit().clear().apply();
                    Intent intent = new Intent(this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
