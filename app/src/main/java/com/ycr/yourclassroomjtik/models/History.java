package com.ycr.yourclassroomjtik.models;

import com.google.firebase.firestore.DocumentId;

public class History {
    @DocumentId
    private String id;

    private String roomId, roomName, userId, purpose, endTime, status;
    private long timestamp;
    private String userEmail; // UBAH: Tambahan variabel email

    // Data Perkuliahan
    private String matkul, dosen, prodi, kelas, angkatan;

    // Data Kegiatan Lainnya
    private String jenisKegiatan, namaKegiatan;

    public History() {} // Konstruktor kosong wajib untuk Firebase

    // --- GETTER & SETTER ---
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getPurpose() { return purpose; }
    public void setPurpose(String purpose) { this.purpose = purpose; }

    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    // UBAH: Tambahan Getter Setter Email
    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public String getMatkul() { return matkul; }
    public void setMatkul(String matkul) { this.matkul = matkul; }

    public String getDosen() { return dosen; }
    public void setDosen(String dosen) { this.dosen = dosen; }

    public String getProdi() { return prodi; }
    public void setProdi(String prodi) { this.prodi = prodi; }

    public String getKelas() { return kelas; }
    public void setKelas(String kelas) { this.kelas = kelas; }

    public String getAngkatan() { return angkatan; }
    public void setAngkatan(String angkatan) { this.angkatan = angkatan; }

    public String getJenisKegiatan() { return jenisKegiatan; }
    public void setJenisKegiatan(String jenisKegiatan) { this.jenisKegiatan = jenisKegiatan; }

    public String getNamaKegiatan() { return namaKegiatan; }
    public void setNamaKegiatan(String namaKegiatan) { this.namaKegiatan = namaKegiatan; }
}