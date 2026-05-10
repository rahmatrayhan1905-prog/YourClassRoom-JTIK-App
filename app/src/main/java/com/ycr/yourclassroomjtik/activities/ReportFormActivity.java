package com.ycr.yourclassroomjtik.activities;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.ycr.yourclassroomjtik.R;
import java.util.HashMap;
import java.util.Map;

public class ReportFormActivity extends AppCompatActivity {

    private MaterialCardView btnBack;
    private TextView tvReportRoomName;
    private TextInputEditText etReportTitle, etReportDescription;
    private MaterialButton btnSubmitReport;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String roomId, roomName, userName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_form);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        btnBack = findViewById(R.id.btnBack);
        tvReportRoomName = findViewById(R.id.tvReportRoomName);
        etReportTitle = findViewById(R.id.etReportTitle);
        etReportDescription = findViewById(R.id.etReportDescription);
        btnSubmitReport = findViewById(R.id.btnSubmitReport);

        roomId = getIntent().getStringExtra("roomId");
        roomName = getIntent().getStringExtra("roomName");

        if (roomName != null) {
            tvReportRoomName.setText("Ruangan: " + roomName);
        }

        fetchUserNameForReport();

        btnBack.setOnClickListener(v -> finish());
        btnSubmitReport.setOnClickListener(v -> submitReport());
    }

    private void fetchUserNameForReport() {
        if (mAuth.getCurrentUser() != null) {
            String email = mAuth.getCurrentUser().getEmail();
            userName = (email != null) ? email.split("@")[0] : "Mahasiswa JTIK";

            // Coba ambil nama asli dari database jika ada
            db.collection("users").document(mAuth.getCurrentUser().getUid()).get()
                    .addOnSuccessListener(document -> {
                        if (document.exists() && document.getString("nama") != null) {
                            userName = document.getString("nama");
                        }
                    });
        }
    }

    private void submitReport() {
        String title = etReportTitle.getText().toString().trim();
        String description = etReportDescription.getText().toString().trim();

        if (title.isEmpty()) {
            etReportTitle.setError("Judul kendala wajib diisi!");
            etReportTitle.requestFocus();
            return;
        }

        if (description.isEmpty()) {
            etReportDescription.setError("Detail kendala wajib diisi!");
            etReportDescription.requestFocus();
            return;
        }

        // Kunci tombol agar tidak dobel klik
        btnSubmitReport.setEnabled(false);
        btnSubmitReport.setText("MENGIRIM...");

        Map<String, Object> reportData = new HashMap<>();
        reportData.put("roomId", roomId);
        reportData.put("roomName", roomName);
        reportData.put("userId", mAuth.getCurrentUser().getUid());
        reportData.put("userName", userName);
        reportData.put("title", title);
        reportData.put("description", description);
        reportData.put("timestamp", System.currentTimeMillis());
        reportData.put("status", "Menunggu"); // Status default

        db.collection("reports").add(reportData)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Laporan berhasil dikirim!", Toast.LENGTH_LONG).show();
                    finish(); // Tutup form dan kembali ke detail ruangan
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Gagal mengirim laporan: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    btnSubmitReport.setEnabled(true);
                    btnSubmitReport.setText("KIRIM LAPORAN");
                });
    }
}