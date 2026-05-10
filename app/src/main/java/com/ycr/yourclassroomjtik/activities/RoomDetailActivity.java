package com.ycr.yourclassroomjtik.activities;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import com.ycr.yourclassroomjtik.R;
import com.ycr.yourclassroomjtik.models.Room;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RoomDetailActivity extends AppCompatActivity {

    private MaterialCardView btnBack;
    private TextView tvDetailRoomName, tvDetailStatus, tvDetailCapacity, tvDetailDescription;
    private ChipGroup cgDetailFacilities;

    private MaterialButton btnScanQR, btnLaporKendala, btnWriteReview;
    private RatingBar rbRoomRating;
    private TextView tvRatingText;
    private LinearLayout llReviewsContainer;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String roomId;
    private boolean isAdmin = false;

    private String currentUserName = "Mahasiswa";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_detail);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        btnBack = findViewById(R.id.btnBack);
        tvDetailRoomName = findViewById(R.id.tvDetailRoomName);
        tvDetailStatus = findViewById(R.id.tvDetailStatus);
        tvDetailCapacity = findViewById(R.id.tvDetailCapacity);
        tvDetailDescription = findViewById(R.id.tvDetailDescription);
        cgDetailFacilities = findViewById(R.id.cgDetailFacilities);

        btnScanQR = findViewById(R.id.btnScanQR);
        btnLaporKendala = findViewById(R.id.btnLaporKendala);
        btnWriteReview = findViewById(R.id.btnWriteReview);
        rbRoomRating = findViewById(R.id.rbRoomRating);
        tvRatingText = findViewById(R.id.tvRatingText);
        llReviewsContainer = findViewById(R.id.llReviewsContainer);

        roomId = getIntent().getStringExtra("roomId");
        isAdmin = getIntent().getBooleanExtra("isAdmin", false);

        if (isAdmin) {
            btnScanQR.setVisibility(View.GONE);
            btnLaporKendala.setVisibility(View.GONE);
            btnWriteReview.setVisibility(View.GONE);
        }

        if (roomId != null) {
            loadRoomDetails(roomId);
            loadReviews(roomId);
        }

        fetchCurrentUserName();

        btnBack.setOnClickListener(v -> finish());

        btnScanQR.setOnClickListener(v -> {
            IntentIntegrator integrator = new IntentIntegrator(this);
            integrator.setCaptureActivity(CaptureAct.class);
            integrator.setOrientationLocked(false);
            integrator.setDesiredBarcodeFormats(IntentIntegrator.QR_CODE);
            integrator.setPrompt("Arahkan kamera ke QR Code Ruangan " + tvDetailRoomName.getText().toString());
            qrScannerLauncher.launch(integrator.createScanIntent());
        });

        btnLaporKendala.setOnClickListener(v -> {
            Intent intent = new Intent(this, ReportFormActivity.class);
            intent.putExtra("roomId", roomId);
            intent.putExtra("roomName", tvDetailRoomName.getText().toString());
            startActivity(intent);
        });

        btnWriteReview.setOnClickListener(v -> {
            showWriteReviewDialog();
        });
    }

    private void fetchCurrentUserName() {
        if (mAuth.getCurrentUser() == null) return;

        String userId = mAuth.getCurrentUser().getUid();
        String email = mAuth.getCurrentUser().getEmail();

        db.collection("users").document(userId).get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                String nama = doc.getString("nama");
                if (nama == null) nama = doc.getString("name");
                if (nama == null) nama = doc.getString("fullName");

                if (nama != null && !nama.isEmpty()) {
                    currentUserName = nama;
                    return;
                }
            }
            if (mAuth.getCurrentUser().getDisplayName() != null && !mAuth.getCurrentUser().getDisplayName().isEmpty()) {
                currentUserName = mAuth.getCurrentUser().getDisplayName();
            } else if (email != null) {
                currentUserName = email.split("@")[0];
                currentUserName = currentUserName.substring(0, 1).toUpperCase() + currentUserName.substring(1);
            }
        }).addOnFailureListener(e -> {
            if (email != null) {
                currentUserName = email.split("@")[0];
            }
        });
    }

    private void showWriteReviewDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_write_review, null);
        RatingBar rbDialog = dialogView.findViewById(R.id.dialogRatingBar);
        TextInputEditText etComment = dialogView.findViewById(R.id.etDialogComment);
        MaterialButton btnSubmit = dialogView.findViewById(R.id.btnSubmitReview);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setView(dialogView)
                .setCancelable(true)
                .create();

        btnSubmit.setOnClickListener(v -> {
            float rating = rbDialog.getRating();
            String comment = etComment.getText().toString().trim();

            if (comment.isEmpty()) {
                etComment.setError("Komentar tidak boleh kosong!");
                etComment.requestFocus();
                return;
            }

            btnSubmit.setEnabled(false);
            btnSubmit.setText("MENGIRIM...");

            Map<String, Object> reviewData = new HashMap<>();
            reviewData.put("userId", mAuth.getCurrentUser().getUid());
            reviewData.put("userName", currentUserName);
            reviewData.put("rating", rating);
            reviewData.put("comment", comment);
            reviewData.put("timestamp", System.currentTimeMillis());

            db.collection("rooms").document(roomId).collection("reviews").add(reviewData)
                    .addOnSuccessListener(documentReference -> {
                        updateRoomAverageRating(rating);
                        Toast.makeText(this, "Ulasan berhasil dikirim! Terima kasih.", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Gagal mengirim ulasan.", Toast.LENGTH_SHORT).show();
                        btnSubmit.setEnabled(true);
                        btnSubmit.setText("KIRIM ULASAN");
                    });
        });

        dialog.show();
    }

    private void updateRoomAverageRating(float newRating) {
        db.collection("rooms").document(roomId).get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                Room room = doc.toObject(Room.class);
                if (room != null) {
                    int currentCount = room.getReviewCount();
                    float currentAvg = room.getAverageRating();

                    int newCount = currentCount + 1;
                    float newAvg = ((currentAvg * currentCount) + newRating) / newCount;

                    db.collection("rooms").document(roomId).update(
                            "averageRating", newAvg,
                            "reviewCount", newCount
                    );
                }
            }
        });
    }

    private void loadRoomDetails(String id) {
        db.collection("rooms").document(id).addSnapshotListener((document, error) -> {
            if (document != null && document.exists()) {
                Room room = document.toObject(Room.class);
                if (room != null) {
                    tvDetailRoomName.setText(room.getRoomName());
                    tvDetailCapacity.setText(room.getCapacity() + " Orang");
                    tvDetailDescription.setText(room.getDescription() != null && !room.getDescription().isEmpty() ? room.getDescription() : "Tidak ada deskripsi.");

                    float avgRating = room.getAverageRating();
                    int revCount = room.getReviewCount();
                    rbRoomRating.setRating(avgRating);
                    tvRatingText.setText(String.format("⭐ %.1f dari 5 Bintang (%d Ulasan)", avgRating, revCount));

                    String status = room.getStatus();
                    tvDetailStatus.setText(status);

                    if (status != null && status.equalsIgnoreCase("Available")) {
                        tvDetailStatus.setTextColor(Color.parseColor("#10B981"));
                        btnScanQR.setEnabled(true);
                        btnScanQR.setAlpha(1.0f);
                        btnScanQR.setBackgroundColor(Color.parseColor("#F97316"));
                        btnScanQR.setText("SCAN KODE QR RUANGAN");
                    } else {
                        tvDetailStatus.setTextColor(status != null && status.equalsIgnoreCase("Occupied") ? Color.RED : Color.parseColor("#F59E0B"));
                        btnScanQR.setEnabled(false);
                        btnScanQR.setAlpha(0.5f);
                        btnScanQR.setBackgroundColor(Color.GRAY);
                        btnScanQR.setText("RUANGAN SEDANG TIDAK TERSEDIA");
                    }

                    List<String> facilities = room.getFacilities();
                    cgDetailFacilities.removeAllViews();
                    if (facilities != null) {
                        for (String facility : facilities) {
                            Chip chip = new Chip(this);
                            String textFacility = facility.trim();
                            chip.setText(textFacility);
                            chip.setChipBackgroundColorResource(R.color.white);
                            chip.setChipStrokeColorResource(R.color.primary_dark);
                            chip.setChipStrokeWidth(2f);
                            chip.setTextColor(Color.parseColor("#1D4ED8"));

                            if (textFacility.equalsIgnoreCase("AC")) chip.setChipIconResource(R.drawable.ic_ac);
                            else if (textFacility.equalsIgnoreCase("Proyektor")) chip.setChipIconResource(R.drawable.ic_projector);
                            else if (textFacility.equalsIgnoreCase("Papan Tulis")) chip.setChipIconResource(R.drawable.ic_board);
                            else if (textFacility.equalsIgnoreCase("Komputer")) chip.setChipIconResource(R.drawable.ic_pc);
                            else if (textFacility.equalsIgnoreCase("Smart TV")) chip.setChipIconResource(R.drawable.ic_tv);
                            else if (textFacility.equalsIgnoreCase("Stop Kontak")) chip.setChipIconResource(R.drawable.ic_socket);

                            chip.setChipIconVisible(true);
                            cgDetailFacilities.addView(chip);
                        }
                    }
                }
            }
        });
    }

    private void loadReviews(String id) {
        db.collection("rooms").document(id).collection("reviews")
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) return;
                    llReviewsContainer.removeAllViews();

                    if (value == null || value.isEmpty()) {
                        TextView tvEmpty = new TextView(this);
                        tvEmpty.setText("Belum ada ulasan untuk ruangan ini.");
                        tvEmpty.setTextColor(Color.GRAY);
                        tvEmpty.setPadding(0, 16, 0, 16);
                        llReviewsContainer.addView(tvEmpty);
                        return;
                    }

                    for (QueryDocumentSnapshot doc : value) {
                        String reviewId = doc.getId(); // Ambil ID Ulasan
                        String user = doc.getString("userName");
                        String comment = doc.getString("comment");
                        Double rating = doc.getDouble("rating");

                        if (user == null) user = "Pengguna Anonim";
                        if (comment == null) comment = "";
                        if (rating == null) rating = 5.0;

                        final double finalRating = rating;

                        View reviewView = getLayoutInflater().inflate(android.R.layout.simple_list_item_2, null);
                        TextView text1 = reviewView.findViewById(android.R.id.text1);
                        TextView text2 = reviewView.findViewById(android.R.id.text2);

                        text1.setText("⭐ " + rating + " - " + user);
                        text1.setTypeface(null, android.graphics.Typeface.BOLD);
                        text1.setTextColor(Color.parseColor("#1E293B"));
                        text1.setPadding(0, 16, 0, 4);

                        text2.setText(comment);
                        text2.setTextColor(Color.parseColor("#64748B"));
                        text2.setPadding(0, 0, 0, 16);

                        if (isAdmin) {
                            // Beri efek visual jika bisa diklik tahan
                            reviewView.setBackgroundResource(android.R.drawable.list_selector_background);

                            reviewView.setOnLongClickListener(v -> {
                                showDeleteReviewDialog(reviewId, finalRating);
                                return true;
                            });
                        }

                        llReviewsContainer.addView(reviewView);

                        View divider = new View(this);
                        divider.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 2));
                        divider.setBackgroundColor(Color.parseColor("#F1F5F9"));
                        llReviewsContainer.addView(divider);
                    }
                });
    }

    private void showDeleteReviewDialog(String reviewId, double deletedRating) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Hapus Ulasan")
                .setMessage("Yakin ingin menghapus ulasan ini? Rating ruangan juga akan dikurangi sesuai bintang ulasan ini.")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    db.collection("rooms").document(roomId).collection("reviews").document(reviewId)
                            .delete()
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(this, "Ulasan berhasil dihapus!", Toast.LENGTH_SHORT).show();
                                recalculateRatingAfterDelete((float) deletedRating);
                            })
                            .addOnFailureListener(e -> Toast.makeText(this, "Gagal menghapus ulasan", Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void recalculateRatingAfterDelete(float deletedRating) {
        db.collection("rooms").document(roomId).get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                Room room = doc.toObject(Room.class);
                if (room != null) {
                    int currentCount = room.getReviewCount();
                    float currentAvg = room.getAverageRating();

                    int newCount = currentCount - 1;
                    float newAvg = 0;

                    if (newCount > 0) {
                        newAvg = ((currentAvg * currentCount) - deletedRating) / newCount;
                    }

                    db.collection("rooms").document(roomId).update(
                            "averageRating", newAvg,
                            "reviewCount", newCount
                    );
                }
            }
        });
    }

    private final ActivityResultLauncher<Intent> qrScannerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                IntentResult intentResult = IntentIntegrator.parseActivityResult(
                        IntentIntegrator.REQUEST_CODE,
                        result.getResultCode(),
                        result.getData()
                );

                if (intentResult != null && intentResult.getContents() != null) {
                    Toast.makeText(this, "QR Valid! Mengalihkan ke Form...", Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(this, BookingFormActivity.class);
                    intent.putExtra("roomId", roomId);
                    intent.putExtra("roomName", tvDetailRoomName.getText().toString());
                    startActivity(intent);

                    finish();
                } else {
                    Toast.makeText(this, "Scan QR Dibatalkan", Toast.LENGTH_SHORT).show();
                }
            }
    );
}