package com.governance.activity;

import com.governance.R;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY = 3000; // 3 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView ivSplashLogo = findViewById(R.id.ivSplashLogo);
        if (ivSplashLogo != null) {
            Glide.with(this)
                 .load(R.drawable.splash)
                 .override(1080, 1920) // Limit rasterization size to avoid "Canvas: trying to draw too large bitmap"
                 .centerCrop()
                 .into(ivSplashLogo);
        }

        new Handler().postDelayed(() -> {
            Class<?> destination = com.governance.etender.api.AdminSession.isLoggedIn(SplashActivity.this)
                    ? com.governance.hub.HubActivity.class
                    : LoginActivity.class;
            startActivity(new Intent(SplashActivity.this, destination));
            finish();
        }, SPLASH_DELAY);
    }
}
