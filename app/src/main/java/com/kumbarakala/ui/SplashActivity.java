package com.kumbarakala.ui;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;

import androidx.appcompat.app.AppCompatActivity;

import com.kumbarakala.R;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DURATION = 2200;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Animate the logo icon with a subtle scale pulse
        View logoIcon = findViewById(R.id.tv_logo_icon);
        if (logoIcon != null) {
            ObjectAnimator scaleX = ObjectAnimator.ofFloat(logoIcon, "scaleX", 0.85f, 1.0f);
            ObjectAnimator scaleY = ObjectAnimator.ofFloat(logoIcon, "scaleY", 0.85f, 1.0f);
            scaleX.setDuration(800);
            scaleY.setDuration(800);
            scaleX.setInterpolator(new AccelerateDecelerateInterpolator());
            scaleY.setInterpolator(new AccelerateDecelerateInterpolator());
            scaleX.start();
            scaleY.start();
        }

        // Navigate to MainActivity after delay
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent = new Intent(SplashActivity.this, MainActivity.class);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            finish();
        }, SPLASH_DURATION);
    }
}
