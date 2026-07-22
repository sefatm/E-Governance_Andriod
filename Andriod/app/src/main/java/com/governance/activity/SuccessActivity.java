package com.governance.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.governance.R;

public class SuccessActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_success);

        String electionName = getIntent().getStringExtra("election_name");

        // Transaction ID generate (random)
        String txnId = "#TXN-2026-" + (int)(Math.random() * 90000 + 10000);

        // Current timestamp
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a",
                java.util.Locale.ENGLISH);
        String dateTime = sdf.format(new java.util.Date());

        ((android.widget.TextView) findViewById(R.id.tvTransactionId)).setText(txnId);
        ((android.widget.TextView) findViewById(R.id.tvDateTime)).setText(dateTime);
        ((android.widget.TextView) findViewById(R.id.tvElectionName)).setText(electionName);

        com.google.android.material.button.MaterialButton btnResults = findViewById(R.id.btnViewResults);
        com.google.android.material.button.MaterialButton btnHome    = findViewById(R.id.btnHome);

        btnResults.setOnClickListener(v -> {
            Toast.makeText(this, "Results will be available once the election is completed.", Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, com.governance.hub.HubActivity.class));
            finishAffinity();
        });

        btnHome.setOnClickListener(v -> {
            startActivity(new Intent(this, com.governance.hub.HubActivity.class));
            finishAffinity();
        });
    }
}
