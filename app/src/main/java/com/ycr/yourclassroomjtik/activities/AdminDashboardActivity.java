package com.ycr.yourclassroomjtik.activities;

import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.WriteBatch;
import com.google.zxing.BarcodeFormat;
import com.journeyapps.barcodescanner.BarcodeEncoder;
import com.ycr.yourclassroomjtik.R;
import com.ycr.yourclassroomjtik.adapters.RoomAdapter;
import com.ycr.yourclassroomjtik.models.Room;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

public class AdminDashboardActivity extends AppCompatActivity {

    private RecyclerView rvAdminRooms;
    private RoomAdapter adapter;
    private List<Room> roomList;
    private FirebaseFirestore db;

    private FloatingActionButton fabAddRoom;
    private MaterialCardView cardHistory, cardUsers, cardReports;
    private ImageView btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        db = FirebaseFirestore.getInstance();

        rvAdminRooms = findViewById(R.id.rvAdminRooms);
        fabAddRoom = findViewById(R.id.fabAddRoom);
        cardHistory = findViewById(R.id.cardHistory);
        cardUsers = findViewById(R.id.cardUsers);
        cardReports = findViewById(R.id.cardReports);
        btnLogout = findViewById(R.id.btnLogout);

        rvAdminRooms.setLayoutManager(new LinearLayoutManager(this));
        roomList = new ArrayList<>();
        adapter = new RoomAdapter(roomList);
        rvAdminRooms.setAdapter(adapter);

        adapter.setOnItemClickListener(new RoomAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Room room) {
                Intent intent = new Intent(AdminDashboardActivity.this, RoomDetailActivity.class);
                intent.putExtra("roomId", room.getId());
                intent.putExtra("isAdmin", true);
                startActivity(intent);
            }

            @Override
            public void onLongItemClick(Room room) {
                showActionDialog(room);
            }
        });

        getRoomsFromFirestore();

        fabAddRoom.setOnClickListener(v -> startActivity(new Intent(this, AddRoomActivity.class)));
        cardHistory.setOnClickListener(v -> startActivity(new Intent(this, AdminHistoryActivity.class)));
        cardUsers.setOnClickListener(v -> startActivity(new Intent(this, AdminUserActivity.class)));
        cardReports.setOnClickListener(v -> startActivity(new Intent(this, AdminReportsActivity.class)));
        btnLogout.setOnClickListener(v -> showLogoutDialog());
    }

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

    private void showLogoutDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Logout Admin")
                .setMessage("Apakah Anda yakin ingin keluar dari Panel Admin?")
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

    private void showActionDialog(Room room) {
        String[] options = {"✏️ Edit Data Ruangan", "🔍 Lihat QR Code", "⚙️ Ubah Status", "🗑️ Hapus Ruangan"};
        new MaterialAlertDialogBuilder(this)
                .setTitle("Kelola " + room.getRoomName())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) goToEdit(room);
                    else if (which == 1) showQRCodeDialog(room);
                    else if (which == 2) showUpdateStatusDialog(room);
                    else if (which == 3) deleteRoom(room);
                })
                .show();
    }

    private void goToEdit(Room room) {
        Intent intent = new Intent(this, EditRoomActivity.class);
        intent.putExtra("roomId", room.getId());
        intent.putExtra("roomName", room.getRoomName());
        intent.putExtra("capacity", room.getCapacity());
        intent.putExtra("description", room.getDescription());
        intent.putStringArrayListExtra("facilities", (ArrayList<String>) room.getFacilities());
        startActivity(intent);
    }

    private void showQRCodeDialog(Room room) {
        try {
            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            Bitmap bitmap = barcodeEncoder.encodeBitmap(room.getId(), BarcodeFormat.QR_CODE, 600, 600);
            ImageView imageView = new ImageView(this);
            imageView.setImageBitmap(bitmap);
            imageView.setPadding(40, 40, 40, 40);

            new MaterialAlertDialogBuilder(this)
                    .setTitle("QR Code: " + room.getRoomName())
                    .setView(imageView)
                    .setPositiveButton("Simpan ke Galeri", (dialog, which) -> {
                        saveImageToGallery(bitmap, room.getRoomName());
                    })
                    .setNegativeButton("Tutup", null)
                    .show();
        } catch (Exception e) {
            Toast.makeText(this, "Gagal membuat QR Code", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveImageToGallery(Bitmap bitmap, String roomName) {
        OutputStream fos;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues resolver = new ContentValues();
                resolver.put(MediaStore.MediaColumns.DISPLAY_NAME, "QR_" + roomName + ".jpg");
                resolver.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg");
                resolver.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/YCR_JTIK");
                Uri imageUri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, resolver);
                fos = getContentResolver().openOutputStream(imageUri);
            } else {
                String imagesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES).toString();
                java.io.File image = new java.io.File(imagesDir, "QR_" + roomName + ".jpg");
                fos = new java.io.FileOutputStream(image);
            }
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);
            if (fos != null) {
                fos.flush();
                fos.close();
            }
            Toast.makeText(this, "QR Code tersimpan di Galeri!", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Gagal menyimpan gambar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void showUpdateStatusDialog(Room room) {
        String[] statuses = {"Available", "Occupied", "Maintenance"};
        new MaterialAlertDialogBuilder(this)
                .setTitle("Ubah Status " + room.getRoomName())
                .setItems(statuses, (dialog, which) -> {
                    String newStatus = statuses[which];

                    if (newStatus.equalsIgnoreCase("Available")) {
                        forceAvailableRoom(room.getId(), room.getRoomName());
                    } else {
                        db.collection("rooms").document(room.getId())
                                .update("status", newStatus)
                                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Status " + room.getRoomName() + " diperbarui!", Toast.LENGTH_SHORT).show());
                    }
                })
                .show();
    }

    private void forceAvailableRoom(String roomId, String roomName) {
        db.collection("rooms").document(roomId).update("status", "Available")
                .addOnSuccessListener(aVoid -> {
                    db.collection("bookings")
                            .whereEqualTo("roomId", roomId)
                            .whereEqualTo("status", "Berlangsung")
                            .get()
                            .addOnSuccessListener(queryDocumentSnapshots -> {

                                WriteBatch batch = db.batch();
                                for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots) {
                                    batch.update(doc.getReference(), "status", "Selesai");
                                }

                                batch.commit().addOnSuccessListener(batchVoid -> {
                                    Toast.makeText(this, "Status " + roomName + " menjadi Available & Riwayat diselesaikan!", Toast.LENGTH_LONG).show();
                                }).addOnFailureListener(e -> {
                                    Toast.makeText(this, "Ruangan kosong, tapi gagal update riwayat.", Toast.LENGTH_SHORT).show();
                                });

                            })
                            .addOnFailureListener(e -> Toast.makeText(this, "Gagal mencari riwayat aktif.", Toast.LENGTH_SHORT).show());
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Gagal mengubah status ruangan.", Toast.LENGTH_SHORT).show());
    }

    private void deleteRoom(Room room) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Hapus Ruangan")
                .setMessage("Yakin ingin menghapus " + room.getRoomName() + "? Data yang dihapus tidak dapat dikembalikan.")
                .setIcon(android.R.drawable.ic_menu_delete)
                .setPositiveButton("Hapus", (dialog, which) -> {
                    db.collection("rooms").document(room.getId())
                            .delete()
                            .addOnSuccessListener(aVoid -> Toast.makeText(this, "Ruangan berhasil dihapus!", Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}