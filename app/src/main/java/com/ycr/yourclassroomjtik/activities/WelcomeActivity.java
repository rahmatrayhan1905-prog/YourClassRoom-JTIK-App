package com.ycr.yourclassroomjtik.activities;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate; // Import wajib untuk mengatur Dark/Light Mode
import com.google.android.material.button.MaterialButton;
import com.ycr.yourclassroomjtik.R;

public class WelcomeActivity extends AppCompatActivity {

    private MaterialButton btnGetStarted;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // --- KUNCI MATI MODE TERANG (ANTI DARK MODE) ---
        // Letakkan di atas setContentView agar UI tidak sempat ter-render dalam mode gelap
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);

        setContentView(R.layout.activity_welcome);

        btnGetStarted = findViewById(R.id.btnGetStarted);

        // Arahkan ke Login Activity saat diklik
        btnGetStarted.setOnClickListener(v -> {
            Intent intent = new Intent(WelcomeActivity.this, LoginActivity.class);
            startActivity(intent);
            // finish() digunakan agar pengguna tidak bisa kembali ke halaman Welcome dengan menekan tombol back HP
            finish();
        });
    }
}