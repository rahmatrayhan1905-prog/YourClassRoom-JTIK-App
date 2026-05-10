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
import com.ycr.yourclassroomjtik.adapters.HistoryAdapter;
import com.ycr.yourclassroomjtik.models.History;
import java.util.ArrayList;
import java.util.List;

public class AdminHistoryActivity extends AppCompatActivity {

    private RecyclerView rvAdminHistory;
    private MaterialCardView btnBack;

    private FirebaseFirestore db;
    private HistoryAdapter adapter;
    private List<History> historyList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_history);

        db = FirebaseFirestore.getInstance();

        btnBack = findViewById(R.id.btnBack);
        rvAdminHistory = findViewById(R.id.rvAdminHistory);

        btnBack.setOnClickListener(v -> finish());

        rvAdminHistory.setLayoutManager(new LinearLayoutManager(this));

        historyList = new ArrayList<>();
        adapter = new HistoryAdapter(historyList);
        rvAdminHistory.setAdapter(adapter);

        adapter.setOnItemClickListener(history -> showDetailDialog(history, true));

        loadAllHistoryData();
    }

    private void loadAllHistoryData() {
        db.collection("bookings")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Gagal memuat riwayat", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (value != null) {
                        historyList.clear();
                        for (QueryDocumentSnapshot doc : value) {
                            History history = doc.toObject(History.class);
                            history.setId(doc.getId()); // Wajib untuk fitur Hapus Admin
                            historyList.add(history);
                        }
                        adapter.notifyDataSetChanged();
                    }
                });
    }

    private void showDetailDialog(History history, boolean isAdmin) {
        StringBuilder detail = new StringBuilder();
        detail.append("Status: ").append(history.getStatus()).append("\n");
        detail.append("Tujuan: ").append(history.getPurpose()).append("\n\n");

        if ("Perkuliahan".equalsIgnoreCase(history.getPurpose())) {
            detail.append("Mata Kuliah: ").append(history.getMatkul() != null ? history.getMatkul() : "-").append("\n");
            detail.append("Dosen: ").append(history.getDosen() != null ? history.getDosen() : "-").append("\n");
            detail.append("Prodi: ").append(history.getProdi() != null ? history.getProdi() : "-").append("\n");
            detail.append("Kelas: ").append(history.getKelas() != null ? history.getKelas() : "-").append("\n");
            detail.append("Angkatan: ").append(history.getAngkatan() != null ? history.getAngkatan() : "-").append("\n");
        } else {
            detail.append("Jenis: ").append(history.getJenisKegiatan() != null ? history.getJenisKegiatan() : "-").append("\n");
            detail.append("Nama Kegiatan: ").append(history.getNamaKegiatan() != null ? history.getNamaKegiatan() : "-").append("\n");
        }
        detail.append("\nBatas Waktu: Pukul ").append(history.getEndTime());

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this)
                .setTitle("Detail Ruangan " + history.getRoomName())
                .setMessage(detail.toString())
                .setPositiveButton("Tutup", null);

        if (isAdmin) {
            builder.setNegativeButton("Hapus Riwayat", (dialog, which) -> {
                db.collection("bookings").document(history.getId()).delete()
                        .addOnSuccessListener(v -> Toast.makeText(this, "Riwayat peminjaman berhasil dihapus!", Toast.LENGTH_SHORT).show())
                        .addOnFailureListener(e -> Toast.makeText(this, "Gagal menghapus riwayat.", Toast.LENGTH_SHORT).show());
            });
        }
        builder.show();
    }
}