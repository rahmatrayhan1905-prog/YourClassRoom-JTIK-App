package com.ycr.yourclassroomjtik.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;
import com.ycr.yourclassroomjtik.R;
import com.ycr.yourclassroomjtik.models.User;
import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    private List<User> userList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(User user);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public UserAdapter(List<User> userList) {
        this.userList = userList;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = userList.get(position);

        // Set Data
        holder.tvName.setText(user.getNama() != null && !user.getNama().isEmpty() ? user.getNama() : "Pengguna YCR");
        holder.tvNim.setText(user.getNim() != null && !user.getNim().isEmpty() ? "NIM: " + user.getNim() : "NIM Tidak Diatur");
        holder.tvEmail.setText(user.getEmail() != null ? user.getEmail() : "Email tidak tersedia");

        // Set Role & Warna Badge Dinamis
        String role = user.getRole() != null ? user.getRole().toLowerCase() : "user";
        holder.tvRole.setText(role);

        if (role.equals("admin")) {
            holder.tvRole.setTextColor(Color.parseColor("#1D4ED8")); // Biru Elektrik Text
            holder.cardRoleBadge.setCardBackgroundColor(Color.parseColor("#DBEAFE")); // Biru Terang Bg
        } else {
            holder.tvRole.setTextColor(Color.parseColor("#F97316")); // Oranye Dinamis Text
            holder.cardRoleBadge.setCardBackgroundColor(Color.parseColor("#FFF7ED")); // Oranye Terang Bg
        }

        // Aksi klik untuk memunculkan pop-up kelola (Hanya jika listener aktif)
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(user);
            }
        });
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    public static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvNim, tvEmail, tvRole;
        MaterialCardView cardRoleBadge;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvUserName);
            tvNim = itemView.findViewById(R.id.tvUserNim);
            tvEmail = itemView.findViewById(R.id.tvUserEmail); // Baru ditambahkan
            tvRole = itemView.findViewById(R.id.tvUserRole);
            cardRoleBadge = itemView.findViewById(R.id.cardRoleBadge); // Baru ditambahkan
        }
    }
}