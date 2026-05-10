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

public class AddRoomActivity extends AppCompatActivity {

    private TextInputEditText etRoomName, etCapacity, etDescription;
    private ChipGroup cgFacilities;
    private MaterialButton btnSaveRoom;
    private MaterialCardView btnBack;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_room);

        db = FirebaseFirestore.getInstance();

        btnBack = findViewById(R.id.btnBack);
        etRoomName = findViewById(R.id.etRoomName);
        etCapacity = findViewById(R.id.etCapacity);
        etDescription = findViewById(R.id.etDescription);
        cgFacilities = findViewById(R.id.cgFacilities);
        btnSaveRoom = findViewById(R.id.btnSaveRoom);

        btnBack.setOnClickListener(v -> finish());

        btnSaveRoom.setOnClickListener(v -> saveRoomData());
    }

    private void saveRoomData() {
        String name = etRoomName.getText().toString().trim();
        String capStr = etCapacity.getText().toString().trim();
        String desc = etDescription.getText().toString().trim();

        if (name.isEmpty() || capStr.isEmpty()) {
            Toast.makeText(this, "Nama Ruangan dan Kapasitas wajib diisi!", Toast.LENGTH_SHORT).show();
            return;
        }

        List<String> selectedFacilities = new ArrayList<>();
        for (int i = 0; i < cgFacilities.getChildCount(); i++) {
            Chip chip = (Chip) cgFacilities.getChildAt(i);
            if (chip.isChecked()) {
                selectedFacilities.add(chip.getText().toString());
            }
        }

        Map<String, Object> room = new HashMap<>();
        room.put("roomName", name);
        room.put("capacity", Integer.parseInt(capStr));
        room.put("description", desc);
        room.put("facilities", selectedFacilities);
        room.put("status", "Available"); // Default saat baru ditambahkan
        room.put("building", "JTIK");

        db.collection("rooms").add(room)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Ruangan " + name + " Berhasil Ditambahkan!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Gagal menambahkan: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}