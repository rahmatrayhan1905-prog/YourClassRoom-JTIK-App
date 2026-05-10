package com.ycr.yourclassroomjtik.adapters;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.ycr.yourclassroomjtik.R;
import com.ycr.yourclassroomjtik.models.History;
import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

    private List<History> historyList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(History history);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public HistoryAdapter(List<History> historyList) {
        this.historyList = historyList;
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history, parent, false);
        return new HistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        History history = historyList.get(position);

        holder.tvRoomName.setText(history.getRoomName());

        // UBAH: Ambil dan set email dari Firebase, kalau kosong tampilkan peringatan
        String email = history.getUserEmail() != null ? history.getUserEmail() : "Email tidak tersedia";
        holder.tvEmail.setText(email);

        String kegiatan = history.getPurpose();
        String detailTeks = "-";

        if ("Perkuliahan".equalsIgnoreCase(kegiatan)) {
            detailTeks = history.getMatkul() != null ? history.getMatkul() : "-";
        } else {
            detailTeks = history.getNamaKegiatan() != null ? history.getNamaKegiatan() : "-";
        }

        holder.tvPurpose.setText(kegiatan + " (" + detailTeks + ")");
        holder.tvTime.setText("Batas Waktu: " + history.getEndTime());

        String status = history.getStatus() != null ? history.getStatus() : "Berlangsung";
        holder.tvStatus.setText(status);

        GradientDrawable bgShape = (GradientDrawable) holder.tvStatus.getBackground().mutate();
        if ("Berlangsung".equalsIgnoreCase(status)) {
            bgShape.setColor(Color.parseColor("#F97316"));
        } else {
            bgShape.setColor(Color.parseColor("#94A3B8"));
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(history);
            }
        });
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    public static class HistoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvRoomName, tvEmail, tvPurpose, tvTime, tvStatus;

        public HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRoomName = itemView.findViewById(R.id.tvHistRoomName);
            tvEmail = itemView.findViewById(R.id.tvHistEmail);
            tvPurpose = itemView.findViewById(R.id.tvHistPurpose);
            tvTime = itemView.findViewById(R.id.tvHistTime);
            tvStatus = itemView.findViewById(R.id.tvHistStatus);
        }
    }
}