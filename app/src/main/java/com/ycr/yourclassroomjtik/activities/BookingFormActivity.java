package com.ycr.yourclassroomjtik.activities;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.ycr.yourclassroomjtik.R;
import com.ycr.yourclassroomjtik.utils.RoomExpiryReceiver;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class BookingFormActivity extends AppCompatActivity {

    private MaterialCardView btnBack;
    private TextView tvBookingRoomName;
    private RadioGroup rgPurpose;
    private RadioButton rbClass;
    private LinearLayout layoutPerkuliahan, layoutLainnya;

    private TextInputEditText etMatkul, etDosen, etProdi, etKelas, etAngkatan;
    private AutoCompleteTextView etJenisKegiatan;
    private TextInputEditText etNamaKegiatan;

    private TextInputEditText etEndTime;
    private MaterialButton btnSubmitBooking;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String roomId, roomName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_form);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        btnBack = findViewById(R.id.btnBack);
        tvBookingRoomName = findViewById(R.id.tvBookingRoomName);
        rgPurpose = findViewById(R.id.rgPurpose);
        rbClass = findViewById(R.id.rbClass);
        layoutPerkuliahan = findViewById(R.id.layoutPerkuliahan);
        layoutLainnya = findViewById(R.id.layoutLainnya);

        etMatkul = findViewById(R.id.etMatkul);
        etDosen = findViewById(R.id.etDosen);
        etProdi = findViewById(R.id.etProdi);
        etKelas = findViewById(R.id.etKelas);
        etAngkatan = findViewById(R.id.etAngkatan);

        etJenisKegiatan = findViewById(R.id.etJenisKegiatan);
        etNamaKegiatan = findViewById(R.id.etNamaKegiatan);
        etEndTime = findViewById(R.id.etEndTime);
        btnSubmitBooking = findViewById(R.id.btnSubmitBooking);

        roomId = getIntent().getStringExtra("roomId");
        roomName = getIntent().getStringExtra("roomName");
        if (roomName != null) tvBookingRoomName.setText("Ruangan: " + roomName);

        String[] listKegiatan = {"Praktikum", "Rapat Organisasi", "Ujian", "Seminar/Webinar", "Sosialisasi", "Pelatihan/Workshop", "Kepanitiaan", "Lain-lain"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, listKegiatan);
        etJenisKegiatan.setAdapter(adapter);

        rgPurpose.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbClass) {
                layoutPerkuliahan.setVisibility(View.VISIBLE);
                layoutLainnya.setVisibility(View.GONE);
            } else {
                layoutPerkuliahan.setVisibility(View.GONE);
                layoutLainnya.setVisibility(View.VISIBLE);
            }
        });

        btnBack.setOnClickListener(v -> finish());
        etEndTime.setOnClickListener(v -> showTimePicker());
        btnSubmitBooking.setOnClickListener(v -> processBooking());
    }

    private void showTimePicker() {
        Calendar c = Calendar.getInstance();
        new TimePickerDialog(this, (view, hour, minute) -> {
            etEndTime.setText(String.format(Locale.getDefault(), "%02d:%02d", hour, minute));
        }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
    }

    private void processBooking() {
        String endTime = etEndTime.getText().toString().trim();
        if (endTime.isEmpty()) {
            Toast.makeText(this, "Jam selesai wajib diisi!", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> bookingData = new HashMap<>();
        bookingData.put("roomId", roomId);
        bookingData.put("roomName", roomName);
        bookingData.put("userId", mAuth.getCurrentUser().getUid());
        bookingData.put("userEmail", mAuth.getCurrentUser().getEmail()); // UBAH: Simpan email user ke database
        bookingData.put("endTime", endTime);
        bookingData.put("timestamp", System.currentTimeMillis());
        bookingData.put("status", "Berlangsung");

        if (rbClass.isChecked()) {
            bookingData.put("purpose", "Perkuliahan");
            bookingData.put("matkul", etMatkul.getText().toString());
            bookingData.put("dosen", etDosen.getText().toString());
            bookingData.put("prodi", etProdi.getText().toString());
            bookingData.put("kelas", etKelas.getText().toString());
            bookingData.put("angkatan", etAngkatan.getText().toString());
        } else {
            bookingData.put("purpose", "Kegiatan Lainnya");
            bookingData.put("jenisKegiatan", etJenisKegiatan.getText().toString());
            bookingData.put("namaKegiatan", etNamaKegiatan.getText().toString());
        }

        btnSubmitBooking.setEnabled(false);
        db.collection("bookings").add(bookingData).addOnSuccessListener(docRef -> {
            db.collection("rooms").document(roomId).update("status", "Occupied").addOnSuccessListener(aVoid -> {
                scheduleRoomExpiry(endTime, roomId, roomName, docRef.getId());
                showSuccessNotification(roomName);
                Toast.makeText(this, "Berhasil Booking!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(this, UserDashboardActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            });
        });
    }

    private void scheduleRoomExpiry(String endTime, String roomId, String roomName, String bookingId) {
        try {
            String[] timeParts = endTime.split(":");
            Calendar calendar = Calendar.getInstance();
            calendar.set(Calendar.HOUR_OF_DAY, Integer.parseInt(timeParts[0]));
            calendar.set(Calendar.MINUTE, Integer.parseInt(timeParts[1]));
            calendar.set(Calendar.SECOND, 0);

            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            Intent intent = new Intent(this, RoomExpiryReceiver.class);
            intent.putExtra("roomId", roomId);
            intent.putExtra("roomName", roomName);
            intent.putExtra("bookingId", bookingId);

            PendingIntent pendingIntent = PendingIntent.getBroadcast(this, (int) System.currentTimeMillis(), intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
            }
        } catch (Exception e) {}
    }

    private void showSuccessNotification(String roomName) {
        android.app.NotificationManager notificationManager = (android.app.NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        String channelId = "ycr_booking_channel_v2";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, "Booking Sukses", android.app.NotificationManager.IMPORTANCE_HIGH);
            android.media.AudioAttributes audioAttributes = new android.media.AudioAttributes.Builder()
                    .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION)
                    .build();
            android.net.Uri soundUri = android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_NOTIFICATION);
            channel.setSound(soundUri, audioAttributes);
            channel.enableVibration(true);
            notificationManager.createNotificationChannel(channel);
        }

        android.net.Uri soundUri = android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_NOTIFICATION);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Booking Berhasil! 🎉")
                .setContentText("Kamu sekarang menggunakan ruangan " + roomName)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setAutoCancel(true);

        notificationManager.notify((int) System.currentTimeMillis(), builder.build());
    }
}