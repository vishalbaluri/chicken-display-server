package com.example.chickendiswebconnection;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;

@SuppressLint("CustomSplashScreen")
public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DURATION = 1300; // 1second

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        ImageView gifImageView = findViewById(R.id.gifImageView);

        Glide.with(this)
                .asGif()
                .load(R.drawable.splashgif1) // Put your GIF in res/drawable
                .into(gifImageView);

        // After delay, open MainActivity
        new Handler().postDelayed(() -> {
            startActivity(new Intent(SplashActivity.this, com.example.chickendiswebconnection.MainActivity.class));
            finish(); // close SplashActivity
        }, SPLASH_DURATION);
    }
}
