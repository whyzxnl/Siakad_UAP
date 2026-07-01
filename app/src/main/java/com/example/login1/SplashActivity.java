package com.example.login1;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                // Check student session
                SharedPreferences userSp = getSharedPreferences("UserSession", Context.MODE_PRIVATE);
                String studentNpm = userSp.getString("npm_aktif", "");
                String studentToken = userSp.getString("token", "");

                // Check admin session
                SharedPreferences adminSp = getSharedPreferences("AdminSession", Context.MODE_PRIVATE);
                String adminUser = adminSp.getString("admin_user", "");
                String adminToken = adminSp.getString("token", "");

                Intent intent;
                if (!studentNpm.isEmpty() && !studentToken.isEmpty()) {
                    intent = new Intent(SplashActivity.this, DashboardActivity.class);
                } else if (!adminUser.isEmpty() && !adminToken.isEmpty()) {
                    intent = new Intent(SplashActivity.this, AdminActivity.class);
                } else {
                    intent = new Intent(SplashActivity.this, MainActivity.class);
                }
                
                startActivity(intent);
                finish();
            }
        }, 2000); // 2 seconds splash is user-friendly
    }
}