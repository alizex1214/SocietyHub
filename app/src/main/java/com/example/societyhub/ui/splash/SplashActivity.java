package com.example.societyhub.ui.splash;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.societyhub.R;
import com.example.societyhub.data.local.SessionManager;
import com.example.societyhub.ui.auth.LoginActivity;
import com.example.societyhub.ui.main.MainActivity;

public class SplashActivity extends AppCompatActivity {
    private static final long DELAY_MS = 1500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            boolean loggedIn = new SessionManager(this).isLoggedIn();
            startActivity(new Intent(this, loggedIn ? MainActivity.class : LoginActivity.class));
            finish();
        }, DELAY_MS);
    }
}
