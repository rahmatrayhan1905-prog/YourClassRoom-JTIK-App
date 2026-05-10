package com.ycr.yourclassroomjtik.activities;

import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.ycr.yourclassroomjtik.R;
import com.ycr.yourclassroomjtik.adapters.UserAdapter;
import com.ycr.yourclassroomjtik.models.User;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminUserActivity extends AppCompatActivity {

    private RecyclerView rvAdminUsers;
    private MaterialCardView btnBack;

    private UserAdapter adapter;
    private List<User> userList;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_user);

        db = FirebaseFirestore.getInstance();

        btnBack = findViewById(R.id.btnBack);
        rvAdminUsers = findViewById(R.id.rvAdminUsers);

        btnBack.setOnClickListener(v -> finish());

        rvAdminUsers.setLayoutManager(new LinearLayoutManager(this));
        userList = new ArrayList<>();
        adapter = new UserAdapter(userList);
        rvAdminUsers.setAdapter(adapter);

        adapter.setOnItemClickListener(this::showActionDialog);

        getUsersFromFirestore();
    }

    private void getUsersFromFirestore() {
        db.collection("users").addSnapshotListener((value, error) -> {
            if (error != null) {
                Toast.makeText(this, "Gagal memuat data pengguna", Toast.LENGTH_SHORT).show();
                return;
            }

            if (value != null) {
                userList.clear();
                for (QueryDocumentSnapshot doc : value) {
                    User user = doc.toObject(User.class);
                    user.setId(doc.getId());
                    userList.add(user);
                }
                adapter.notifyDataSetChanged();
            }
        });
    }

    private void showActionDialog(User user) {
        String namaUser = user.getNama() != null ? user.getNama() : "Pengguna";

        // Menambahkan opsi Edit Nama & NIM
        String[] options = {"✏️ Edit Nama & NIM", "⚙️ Ubah Role Akun", "🗑️ Hapus Pengguna"};
        new MaterialAlertDialogBuilder(this)
                .setTitle("Kelola " + namaUser)
                .setItems(options, (dialog, which) -> {
                    if (which == 0) showUpdateDataDialog(user);
                    else if (which == 1) showUpdateRoleDialog(user, namaUser);
                    else if (which == 2) deleteUser(user, namaUser);
                })
                .show();
    }

    private void showUpdateDataDialog(User user) {
        // Membuat layout container untuk inputan
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (24 * getResources().getDisplayMetrics().density); // Konversi ke DP
        layout.setPadding(padding, padding, padding, padding);

        // Input untuk Nama
        EditText etNama = new EditText(this);
        etNama.setHint("Nama Lengkap");
        etNama.setText(user.getNama());
        layout.addView(etNama);

        // Input untuk NIM
        EditText etNim = new EditText(this);
        etNim.setHint("NIM Mahasiswa");
        etNim.setText(user.getNim());
        etNim.setInputType(InputType.TYPE_CLASS_NUMBER); // Hanya angka

        // Memberi jarak sedikit ke atas untuk NIM
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, (int) (16 * getResources().getDisplayMetrics().density), 0, 0);
        etNim.setLayoutParams(params);

        layout.addView(etNim);

        new MaterialAlertDialogBuilder(this)
                .setTitle("Edit Data Pengguna")
                .setView(layout)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String newNama = etNama.getText().toString().trim();
                    String newNim = etNim.getText().toString().trim();

                    if (newNama.isEmpty() || newNim.isEmpty()) {
                        Toast.makeText(this, "Nama dan NIM tidak boleh kosong!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Update ke Firestore
                    Map<String, Object> updates = new HashMap<>();
                    updates.put("nama", newNama);
                    updates.put("nim", newNim);

                    db.collection("users").document(user.getId())
                            .update(updates)
                            .addOnSuccessListener(aVoid -> Toast.makeText(this, "Data berhasil diperbarui!", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e -> Toast.makeText(this, "Gagal memperbarui data!", Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    // FUNGSI UPDATE ROLE
    private void showUpdateRoleDialog(User user, String namaUser) {
        String[] roles = {"admin", "user"};
        new MaterialAlertDialogBuilder(this)
                .setTitle("Pilih Role untuk " + namaUser)
                .setItems(roles, (dialog, which) -> {
                    String newRole = roles[which];
                    db.collection("users").document(user.getId())
                            .update("role", newRole)
                            .addOnSuccessListener(aVoid -> Toast.makeText(this, "Role berhasil diubah menjadi " + newRole, Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e -> Toast.makeText(this, "Gagal mengubah role!", Toast.LENGTH_SHORT).show());
                })
                .show();
    }

    // FUNGSI DELETE USER
    private void deleteUser(User user, String namaUser) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Hapus Pengguna")
                .setMessage("Yakin ingin menghapus " + namaUser + "? Akun ini akan dihapus dari database YCR JTIK.")
                .setIcon(android.R.drawable.ic_menu_delete)
                .setPositiveButton("Hapus", (dialog, which) -> {
                    db.collection("users").document(user.getId())
                            .delete()
                            .addOnSuccessListener(aVoid -> Toast.makeText(this, "Pengguna berhasil dihapus!", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e -> Toast.makeText(this, "Gagal menghapus pengguna!", Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}