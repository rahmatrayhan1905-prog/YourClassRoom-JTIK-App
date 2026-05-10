package com.ycr.yourclassroomjtik.adapters;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.ycr.yourclassroomjtik.R;
import com.ycr.yourclassroomjtik.models.Room;
import java.util.List;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {

    private List<Room> roomList;
    private OnItemClickListener listener;

    // UBAH: Interface sekarang punya 2 fungsi (Klik Pendek & Klik Lama)
    public interface OnItemClickListener {
        void onItemClick(Room room);
        void onLongItemClick(Room room);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public RoomAdapter(List<Room> roomList) {
        this.roomList = roomList;
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_room, parent, false);
        return new RoomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        Room room = roomList.get(position);
        holder.tvName.setText(room.getRoomName());

        // UBAH: Jadikan text tvBuilding sebagai penampil Bintang Rating
        holder.tvBuilding.setText("⭐ " + room.getAverageRating());

        holder.tvCapacity.setText("Kapasitas: " + String.valueOf(room.getCapacity()));

        // Logika Warna Dinamis Status
        String status = room.getStatus();
        holder.tvStatus.setText(status);

        if (status != null) {
            if (status.equalsIgnoreCase("Available")) {
                holder.tvStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#10B981"))); // Hijau
            } else if (status.equalsIgnoreCase("Occupied")) {
                holder.tvStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#EF4444"))); // Merah
            } else if (status.equalsIgnoreCase("Maintenance")) {
                holder.tvStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#F59E0B"))); // Oranye
            } else {
                holder.tvStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#94A3B8"))); // Abu-abu
            }
        }

        // KLIK PENDEK
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(room);
            }
        });

        // KLIK LAMA (Tahan)
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onLongItemClick(room);
            }
            return true; // True berarti event ini selesai, klik pendek tidak akan terpanggil
        });
    }

    @Override
    public int getItemCount() {
        return roomList.size();
    }

    public static class RoomViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvBuilding, tvCapacity, tvStatus;

        public RoomViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvItemRoomName);
            tvBuilding = itemView.findViewById(R.id.tvItemBuilding);
            tvCapacity = itemView.findViewById(R.id.tvItemCapacity);
            tvStatus = itemView.findViewById(R.id.tvItemStatus);
        }
    }
}