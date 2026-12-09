package com.example.nadiraresident;


import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Delay selama 3 detik (3000 ms) lalu pindah ke Login
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                // Nanti kita buat LoginActivity di tahap berikutnya
                // Untuk sekarang, kita arahkan ke MainActivity dulu agar tidak error
                // Di dalam postDelayed Runnable
                Intent intent = new Intent(SplashActivity.this, LoginActivity.class); // Ganti MainActivity jadi LoginActivity
                startActivity(intent);
                finish();
            }
        }, 3000);
    }
}
