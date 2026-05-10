package com.ycr.yourclassroomjtik.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import com.ycr.yourclassroomjtik.R;
import com.ycr.yourclassroomjtik.adapters.RoomAdapter;
import com.ycr.yourclassroomjtik.models.Room;
import java.util.ArrayList;
import java.util.List;

public class UserDashboardActivity extends AppCompatActivity {

    private RecyclerView rvUserRooms;
    private RoomAdapter adapter;
    private List<Room> roomList;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    private MaterialCardView cardHistory, cardScanQR, cardProfile, btnLogout;
    private TextView tvGreeting;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_dashboard);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        rvUserRooms = findViewById(R.id.rvUserRooms);
        cardHistory = findViewById(R.id.cardHistory);
        cardScanQR = findViewById(R.id.cardScanQR);
        cardProfile = findViewById(R.id.cardProfile);
        btnLogout = findViewById(R.id.btnLogout);
        tvGreeting = findViewById(R.id.tvGreeting);

        fetchUserName();

        rvUserRooms.setLayoutManager(new LinearLayoutManager(this));
        roomList = new ArrayList<>();
        adapter = new RoomAdapter(roomList);
        rvUserRooms.setAdapter(adapter);

        adapter.setOnItemClickListener(new RoomAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Room room) {
                Intent intent = new Intent(UserDashboardActivity.this, RoomDetailActivity.class);
                intent.putExtra("roomId", room.getId());
                startActivity(intent);
            }

            @Override
            public void onLongItemClick(Room room) {
                // Biarkan kosong untuk User
            }
        });

        getRoomsFromFirestore();

        cardHistory.setOnClickListener(v -> startActivity(new Intent(this, UserHistoryActivity.class)));
        cardProfile.setOnClickListener(v -> startActivity(new Intent(this, UserProfileActivity.class)));
        btnLogout.setOnClickListener(v -> showLogoutDialog());

        cardScanQR.setOnClickListener(v -> {
            IntentIntegrator integrator = new IntentIntegrator(this);
            integrator.setCaptureActivity(CaptureAct.class);
            integrator.setOrientationLocked(false);
            integrator.setDesiredBarcodeFormats(IntentIntegrator.QR_CODE);
            integrator.setPrompt("Arahkan kamera ke QR Code Ruangan YCR");
            qrScannerLauncher.launch(integrator.createScanIntent());
        });
    }

    private void fetchUserName() {
        if (mAuth.getCurrentUser() == null) return;

        String userId = mAuth.getCurrentUser().getUid();
        String userEmail = mAuth.getCurrentUser().getEmail();

        db.collection("users").document(userId).get().addOnSuccessListener(document -> {
            String namaPanggilan = null;

            if (document.exists()) {
                String namaFull = document.getString("nama");
                if (namaFull == null) namaFull = document.getString("name");
                if (namaFull == null) namaFull = document.getString("fullName");

                if (namaFull != null && !namaFull.isEmpty()) {
                    namaPanggilan = namaFull.split(" ")[0];
                }
            }

            if (namaPanggilan == null && mAuth.getCurrentUser().getDisplayName() != null && !mAuth.getCurrentUser().getDisplayName().isEmpty()) {
                namaPanggilan = mAuth.getCurrentUser().getDisplayName().split(" ")[0];
            }

            if (namaPanggilan == null && userEmail != null) {
                namaPanggilan = userEmail.split("@")[0];
                namaPanggilan = namaPanggilan.substring(0, 1).toUpperCase() + namaPanggilan.substring(1);
            }

            if (namaPanggilan != null) {
                tvGreeting.setText("Halo, " + namaPanggilan);
            }

        }).addOnFailureListener(e -> {
            if (userEmail != null) {
                String namaFallback = userEmail.split("@")[0];
                namaFallback = namaFallback.substring(0, 1).toUpperCase() + namaFallback.substring(1);
                tvGreeting.setText("Halo, " + namaFallback);
            }
        });
    }

    // --- FIX: MENGURUTKAN RUANGAN A-Z ---
    private void getRoomsFromFirestore() {
        db.collection("rooms")
                .orderBy("roomName", com.google.firebase.firestore.Query.Direction.ASCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Gagal memuat data ruangan", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (value != null) {
                        roomList.clear();
                        for (QueryDocumentSnapshot doc : value) {
                            Room room = doc.toObject(Room.class);
                            room.setId(doc.getId());
                            roomList.add(room);
                        }
                        adapter.notifyDataSetChanged();
                    }
                });
    }

    private final ActivityResultLauncher<Intent> qrScannerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                IntentResult intentResult = IntentIntegrator.parseActivityResult(
                        IntentIntegrator.REQUEST_CODE, result.getResultCode(), result.getData());

                if (intentResult != null && intentResult.getContents() != null) {
                    String scannedRoomId = intentResult.getContents();
                    validateAndBooking(scannedRoomId);
                } else {
                    Toast.makeText(this, "Scan QR Dibatalkan", Toast.LENGTH_SHORT).show();
                }
            }
    );

    private void validateAndBooking(String roomId) {
        Toast.makeText(this, "Memeriksa ketersediaan ruangan...", Toast.LENGTH_SHORT).show();

        db.collection("rooms").document(roomId).get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        String status = document.getString("status");
                        String roomName = document.getString("roomName");

                        if (status != null && status.equalsIgnoreCase("Available")) {
                            Toast.makeText(this, "Ruangan Tersedia!", Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(this, BookingFormActivity.class);
                            intent.putExtra("roomId", roomId);
                            intent.putExtra("roomName", roomName);
                            startActivity(intent);
                        } else {
                            new MaterialAlertDialogBuilder(this)
                                    .setTitle("Ruangan Tidak Tersedia")
                                    .setMessage("Maaf, " + roomName + " saat ini sedang berstatus: " + status + ".")
                                    .setPositiveButton("Tutup", null)
                                    .show();
                        }
                    } else {
                        Toast.makeText(this, "QR Code tidak dikenali / Ruangan tidak ada!", Toast.LENGTH_LONG).show();
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Gagal terhubung ke server.", Toast.LENGTH_SHORT).show());
    }

    private void showLogoutDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Keluar Akun")
                .setMessage("Apakah Anda yakin ingin keluar?")
                .setPositiveButton("Ya, Keluar", (dialog, which) -> {
                    FirebaseAuth.getInstance().signOut();
                    Intent intent = new Intent(this, WelcomeActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}