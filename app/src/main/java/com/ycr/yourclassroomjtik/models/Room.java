package com.ycr.yourclassroomjtik.models;

import com.google.firebase.firestore.DocumentId;
import java.util.List;

public class Room {
    @DocumentId
    private String id;

    private String roomName;
    private long capacity;
    private String description;
    private String status;
    private List<String> facilities;

    // --- TAMBAHAN BARU UNTUK FITUR RATING ---
    private float averageRating; // Rata-rata bintang (1.0 - 5.0)
    private int reviewCount;     // Jumlah orang yang memberi ulasan

    public Room() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }

    public long getCapacity() { return capacity; }
    public void setCapacity(long capacity) { this.capacity = capacity; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<String> getFacilities() { return facilities; }
    public void setFacilities(List<String> facilities) { this.facilities = facilities; }

    // --- GETTER & SETTER RATING ---
    public float getAverageRating() { return averageRating; }
    public void setAverageRating(float averageRating) { this.averageRating = averageRating; }

    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }
}