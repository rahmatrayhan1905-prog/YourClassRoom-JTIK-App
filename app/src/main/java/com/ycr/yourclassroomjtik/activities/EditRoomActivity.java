package com.ycr.yourclassroomjtik.activities;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;
import com.ycr.yourclassroomjtik.R;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EditRoomActivity extends AppCompatActivity {

    private TextInputEditText etEditRoomName, etEditCapacity, etEditDescription;
    private ChipGroup cgEditFacilities;
    private MaterialButton btnUpdateRoom;
    private MaterialCardView btnBack;

    private FirebaseFirestore db;
    private String roomId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_room);

        db = FirebaseFirestore.getInstance();

        btnBack = findViewById(R.id.btnBack);
        etEditRoomName = findViewById(R.id.etEditRoomName);
        etEditCapacity = findViewById(R.id.etEditCapacity);
        etEditDescription = findViewById(R.id.etEditDescription);
        cgEditFacilities = findViewById(R.id.cgEditFacilities);
        btnUpdateRoom = findViewById(R.id.btnUpdateRoom);

        roomId = getIntent().getStringExtra("roomId");
        if (roomId != null) {
            loadRoomData(roomId);
        } else {
            Toast.makeText(this, "ID Ruangan tidak ditemukan!", Toast.LENGTH_SHORT).show();
            finish();
        }

        btnBack.setOnClickListener(v -> finish());
        btnUpdateRoom.setOnClickListener(v -> updateRoomData());
    }

    private void loadRoomData(String id) {
        db.collection("rooms").document(id).get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        etEditRoomName.setText(document.getString("roomName"));

                        Long capacity = document.getLong("capacity");
                        if (capacity != null) {
                            etEditCapacity.setText(String.valueOf(capacity));
                        }

                        etEditDescription.setText(document.getString("description"));

                        // Centang fasilitas yang ada
                        List<String> facilities = (List<String>) document.get("facilities");
                        if (facilities != null) {
                            for (int i = 0; i < cgEditFacilities.getChildCount(); i++) {
                                Chip chip = (Chip) cgEditFacilities.getChildAt(i);
                                if (facilities.contains(chip.getText().toString())) {
                                    chip.setChecked(true);
                                }
                            }
                        }
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Gagal memuat data ruangan", Toast.LENGTH_SHORT).show());
    }

    private void updateRoomData() {
        String name = etEditRoomName.getText().toString().trim();
        String capStr = etEditCapacity.getText().toString().trim();
        String desc = etEditDescription.getText().toString().trim();

        if (name.isEmpty() || capStr.isEmpty()) {
            Toast.makeText(this, "Nama Ruangan dan Kapasitas wajib diisi!", Toast.LENGTH_SHORT).show();
            return;
        }

        List<String> selectedFacilities = new ArrayList<>();
        for (int i = 0; i < cgEditFacilities.getChildCount(); i++) {
            Chip chip = (Chip) cgEditFacilities.getChildAt(i);
            if (chip.isChecked()) {
                selectedFacilities.add(chip.getText().toString());
            }
        }

        Map<String, Object> updates = new HashMap<>();
        updates.put("roomName", name);
        updates.put("capacity", Integer.parseInt(capStr));
        updates.put("description", desc);
        updates.put("facilities", selectedFacilities);

        db.collection("rooms").document(roomId)
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Data Ruangan Berhasil Diperbarui!", Toast.LENGTH_SHORT).show();
                    finish(); // Kembali ke halaman sebelumnya setelah sukses
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Gagal memperbarui: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}