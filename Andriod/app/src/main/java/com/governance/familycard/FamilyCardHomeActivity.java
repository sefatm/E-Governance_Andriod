package com.governance.familycard;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.governance.R;

public class FamilyCardHomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_familycard_home);

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        findViewById(R.id.cardApply).setOnClickListener(v ->
                startActivity(new Intent(this, FamilyCardApplyActivity.class)));

        findViewById(R.id.cardStatus).setOnClickListener(v ->
                startActivity(new Intent(this, FamilyCardStatusActivity.class)));

        // Admin Panel badge hidden for citizens — routing handled in HubActivity
        android.widget.TextView tvAdminAction = findViewById(R.id.tvAdminAction);
        tvAdminAction.setVisibility(android.view.View.GONE);
    }
}
