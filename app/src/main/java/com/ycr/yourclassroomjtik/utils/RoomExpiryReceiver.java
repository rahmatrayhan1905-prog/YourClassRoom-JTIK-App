package com.ycr.yourclassroomjtik.utils;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import com.google.firebase.firestore.FirebaseFirestore;
import com.ycr.yourclassroomjtik.R;
import com.ycr.yourclassroomjtik.activities.UserHistoryActivity;

public class RoomExpiryReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String roomId = intent.getStringExtra("roomId");
        String roomName = intent.getStringExtra("roomName");
        String bookingId = intent.getStringExtra("bookingId");

        // 1. Update Database: Ruangan jadi "Available", Riwayat jadi "Selesai"
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        if (roomId != null) db.collection("rooms").document(roomId).update("status", "Available");
        if (bookingId != null) db.collection("bookings").document(bookingId).update("status", "Selesai");

        // 2. Tampilkan Notifikasi dengan Suara
        showExpiryNotification(context, roomName);
    }

    private void showExpiryNotification(Context context, String roomName) {
        NotificationManager notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        String channelId = "ycr_expiry_channel";

        // WAJIB untuk Android 8 (Oreo) ke atas
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, "Peringatan Waktu Habis", NotificationManager.IMPORTANCE_HIGH);
            notificationManager.createNotificationChannel(channel);
        }

        // Aksi kalau notifikasinya diklik -> Buka Riwayat
        Intent intent = new Intent(context, UserHistoryActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, (int) System.currentTimeMillis(), intent, PendingIntent.FLAG_IMMUTABLE);

        // Ambil suara notifikasi bawaan HP
        Uri alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_hello) // Bisa diganti @drawable/logo_ycr kalau kamu punya
                .setContentTitle("Waktu Habis! ⏰")
                .setContentText("Waktu penggunaan ruangan " + roomName + " telah selesai.")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setSound(alarmSound) // PASANG SUARA
                .setVibrate(new long[]{1000, 1000, 1000, 1000, 1000}) // Getar heboh
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        notificationManager.notify((int) System.currentTimeMillis(), builder.build());
    }
}