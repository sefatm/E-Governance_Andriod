package com.governance.health;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.governance.R;

public class HealthHomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_health_home);

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        findViewById(R.id.cardRegister).setOnClickListener(v ->
                startActivity(new Intent(this, EpiRegisterActivity.class)));

        findViewById(R.id.cardCheck).setOnClickListener(v ->
                startActivity(new Intent(this, EpiScheduleActivity.class)));

        // Admin Panel badge hidden for citizens — routing handled in HubActivity
        android.widget.TextView tvAdminAction = findViewById(R.id.tvAdminAction);
        tvAdminAction.setVisibility(android.view.View.GONE);
    }
}
