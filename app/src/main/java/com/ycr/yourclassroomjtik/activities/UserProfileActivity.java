package com.ycr.yourclassroomjtik.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.ycr.yourclassroomjtik.R;
import java.util.HashMap;
import java.util.Map;

public class UserProfileActivity extends AppCompatActivity {

    private MaterialCardView btnBack;
    private TextView tvProfileName, tvProfileNim, tvProfileEmail;
    private MaterialButton btnRealLogout, btnEditProfile;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    // Variabel untuk menyimpan data sementara agar bisa ditampilkan di form edit
    private String currentName = "";
    private String currentNim = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_profile);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnBack = findViewById(R.id.btnBack);
        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileNim = findViewById(R.id.tvProfileNim);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        btnRealLogout = findViewById(R.id.btnRealLogout);
        btnEditProfile = findViewById(R.id.btnEditProfile);

        btnBack.setOnClickListener(v -> finish());
        btnRealLogout.setOnClickListener(v -> showLogoutDialog());

        // Aksi Tombol Edit Profil
        btnEditProfile.setOnClickListener(v -> showEditProfileDialog());

        loadUserProfile();
    }

    private void loadUserProfile() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            String uid = currentUser.getUid();
            tvProfileEmail.setText(currentUser.getEmail());

            db.collection("users").document(uid).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            currentName = documentSnapshot.getString("nama");
                            currentNim = documentSnapshot.getString("nim");

                            if (currentName == null) currentName = "";
                            if (currentNim == null) currentNim = "";

                            tvProfileName.setText(currentName.isEmpty() ? "Nama Tidak Tersedia" : currentName);
                            tvProfileNim.setText("NIM: " + (currentNim.isEmpty() ? "-" : currentNim));
                        }
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Gagal memuat data profil", Toast.LENGTH_SHORT).show());
        }
    }

    // FUNGSI EDIT PROFIL MENGGUNAKAN POP-UP DIALOG
    private void showEditProfileDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (24 * getResources().getDisplayMetrics().density);
        layout.setPadding(padding, padding, padding, padding);

        EditText etNama = new EditText(this);
        etNama.setHint("Nama Lengkap");
        etNama.setText(currentName);
        layout.addView(etNama);

        EditText etNim = new EditText(this);
        etNim.setHint("NIM Mahasiswa");
        etNim.setText(currentNim);
        etNim.setInputType(InputType.TYPE_CLASS_NUMBER);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, (int) (16 * getResources().getDisplayMetrics().density), 0, 0);
        etNim.setLayoutParams(params);

        layout.addView(etNim);

        new MaterialAlertDialogBuilder(this)
                .setTitle("Edit Profil Saya")
                .setView(layout)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String newNama = etNama.getText().toString().trim();
                    String newNim = etNim.getText().toString().trim();

                    if (newNama.isEmpty() || newNim.isEmpty()) {
                        Toast.makeText(this, "Nama dan NIM tidak boleh kosong!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    FirebaseUser currentUser = mAuth.getCurrentUser();
                    if (currentUser != null) {
                        Map<String, Object> updates = new HashMap<>();
                        updates.put("nama", newNama);
                        updates.put("nim", newNim);

                        db.collection("users").document(currentUser.getUid())
                                .update(updates)
                                .addOnSuccessListener(aVoid -> {
                                    Toast.makeText(this, "Profil berhasil diperbarui!", Toast.LENGTH_SHORT).show();
                                    // Update UI langsung tanpa perlu refresh halaman
                                    currentName = newNama;
                                    currentNim = newNim;
                                    tvProfileName.setText(currentName);
                                    tvProfileNim.setText("NIM: " + currentNim);
                                })
                                .addOnFailureListener(e -> Toast.makeText(this, "Gagal memperbarui profil!", Toast.LENGTH_SHORT).show());
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void showLogoutDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Konfirmasi Logout")
                .setMessage("Apakah Anda yakin ingin keluar dari akun ini?")
                .setPositiveButton("Ya, Keluar", (dialog, which) -> {
                    mAuth.signOut();
                    Intent intent = new Intent(UserProfileActivity.this, WelcomeActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}