package com.ycr.yourclassroomjtik.models;

public class User {
    private String id;
    private String nama;
    private String nim;
    private String email;
    private String role;

    public User() {
        // Default constructor wajib untuk Firebase
    }

    public User(String nama, String nim, String email, String role) {
        this.nama = nama;
        this.nim = nim;
        this.email = email;
        this.role = role;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getNim() { return nim; }
    public void setNim(String nim) { this.nim = nim; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}