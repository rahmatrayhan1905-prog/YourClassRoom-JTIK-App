package com.ycr.yourclassroomjtik.activities;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.ycr.yourclassroomjtik.R;
import com.ycr.yourclassroomjtik.adapters.ReportAdapter;
import com.ycr.yourclassroomjtik.models.Report;
import java.util.ArrayList;
import java.util.List;

public class AdminReportsActivity extends AppCompatActivity {

    private MaterialCardView btnBack;
    private RecyclerView rvAdminReports;
    private ReportAdapter adapter;
    private List<Report> reportList;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_reports);

        db = FirebaseFirestore.getInstance();
        btnBack = findViewById(R.id.btnBack);
        rvAdminReports = findViewById(R.id.rvAdminReports);

        rvAdminReports.setLayoutManager(new LinearLayoutManager(this));
        reportList = new ArrayList<>();
        adapter = new ReportAdapter(reportList);
        rvAdminReports.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());

        adapter.setOnItemClickListener(this::showActionDialog);

        loadReports();
    }

    private void loadReports() {
        // Ambil data laporan diurutkan dari yang terbaru
        db.collection("reports")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Gagal memuat laporan", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (value != null) {
                        reportList.clear();
                        for (QueryDocumentSnapshot doc : value) {
                            Report report = doc.toObject(Report.class);
                            report.setId(doc.getId());
                            reportList.add(report);
                        }
                        adapter.notifyDataSetChanged();
                    }
                });
    }

    private void showActionDialog(Report report) {
        String[] options = {"Tandai Diproses", "Tandai Selesai", "Hapus Laporan"};
        new MaterialAlertDialogBuilder(this)
                .setTitle("Kelola Laporan: " + report.getTitle())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) updateReportStatus(report.getId(), "Diproses");
                    else if (which == 1) updateReportStatus(report.getId(), "Selesai");
                    else if (which == 2) deleteReport(report.getId());
                })
                .show();
    }

    private void updateReportStatus(String id, String status) {
        db.collection("reports").document(id).update("status", status)
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Status diubah menjadi " + status, Toast.LENGTH_SHORT).show());
    }

    private void deleteReport(String id) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Hapus Laporan")
                .setMessage("Yakin ingin menghapus laporan ini?")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    db.collection("reports").document(id).delete()
                            .addOnSuccessListener(aVoid -> Toast.makeText(this, "Laporan dihapus", Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}