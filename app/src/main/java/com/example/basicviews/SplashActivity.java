package com.example.basicviews;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.example.basicviews.utils.TokenManager;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        TokenManager tokenManager = new TokenManager(this);
        Intent intent;
        if (tokenManager.getToken() != null && tokenManager.getUserId() != -1) {
            intent = new Intent(this, CategoriesActivity.class);
        } else {
            // If we have a partial session (token but no userId), clear it to be safe
            if (tokenManager.getToken() != null) {
                tokenManager.clearToken();
            }
            intent = new Intent(this, LoginActivity.class);
        }
        startActivity(intent);
        finish();
    }
}
