package com.example.cricscore.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.BounceInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.cricscore.MainActivity;
import com.example.cricscore.R;
import com.example.cricscore.dataBase.EdgeToEdgeHelper;

public class SplashActivity extends AppCompatActivity {

    private final Handler handler = new Handler(Looper.getMainLooper());
    private ImageView ivBall;
    private TextView tvAppName;
    private boolean hasNavigated = false;

    private final Runnable navigateRunnable = this::navigateToMain;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdgeHelper.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ivBall = findViewById(R.id.ivBall);
        tvAppName = findViewById(R.id.tvAppName);

        // Tap anywhere to skip splash
        findViewById(android.R.id.content).setOnClickListener(v -> navigateToMain());

        // 1. Spinning Animation
        ivBall.animate()
                .rotationBy(1080)
                .setDuration(1500)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();

        // 2. Falling/Bouncing Animation
        ivBall.setTranslationY(-900f);
        ivBall.animate()
                .translationY(0)
                .setDuration(1100)
                .setInterpolator(new BounceInterpolator())
                .start();

        // 3. App Name Zoom-In Animation
        tvAppName.postDelayed(() -> {
            if (isFinishing() || isDestroyed()) return;
            tvAppName.setAlpha(0f);
            tvAppName.setScaleX(0.2f);
            tvAppName.setScaleY(0.2f);
            tvAppName.animate()
                    .alpha(1f)
                    .scaleX(1.15f)
                    .scaleY(1.15f)
                    .setDuration(600)
                    .setInterpolator(new OvershootInterpolator())
                    .withEndAction(() -> tvAppName.animate()
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setDuration(200)
                            .start())
                    .start();
        }, 700);

        // Transition to MainActivity
        handler.postDelayed(navigateRunnable, 1800);
    }

    private void navigateToMain() {
        if (hasNavigated || isFinishing() || isDestroyed()) return;
        hasNavigated = true;
        handler.removeCallbacksAndMessages(null);
        startActivity(new Intent(SplashActivity.this, MainActivity.class));
        finish();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (ivBall != null) ivBall.animate().cancel();
        if (tvAppName != null) tvAppName.animate().cancel();
        super.onDestroy();
    }
}
