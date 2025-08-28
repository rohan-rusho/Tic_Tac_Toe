package com.xo68.xyz;


import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.splash_activity);

        ImageView logo = findViewById(R.id.logoImage);
        TextView title = findViewById(R.id.logoText);

        logo.setAlpha(0f);
        logo.setScaleX(0.5f);
        logo.setScaleY(0.5f);
        title.setAlpha(0f);
        title.setScaleX(0.5f);
        title.setScaleY(0.5f);

        logo.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(1500).start();
        title.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(1500).start();

        new Handler().postDelayed(() -> {
            startActivity(new Intent(SplashActivity.this, MainActivity.class));
            finish();
        }, 2000);
    }
}