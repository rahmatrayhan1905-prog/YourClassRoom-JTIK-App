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
import com.ycr.yourclassroomjtik.models.Report;
import java.util.List;

public class ReportAdapter extends RecyclerView.Adapter<ReportAdapter.ReportViewHolder> {

    private List<Report> reportList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Report report);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public ReportAdapter(List<Report> reportList) {
        this.reportList = reportList;
    }

    @NonNull
    @Override
    public ReportViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_report, parent, false);
        return new ReportViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReportViewHolder holder, int position) {
        Report report = reportList.get(position);

        holder.tvRoom.setText(report.getRoomName());
        holder.tvTitle.setText(report.getTitle());
        holder.tvDesc.setText(report.getDescription());
        holder.tvSender.setText("Pelapor: " + report.getUserName());

        String status = report.getStatus() != null ? report.getStatus() : "Menunggu";
        holder.tvStatus.setText(status);

        if (status.equalsIgnoreCase("Selesai")) {
            holder.tvStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#10B981"))); // Hijau
        } else if (status.equalsIgnoreCase("Diproses")) {
            holder.tvStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#F59E0B"))); // Oranye
        } else {
            holder.tvStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#EF4444"))); // Merah
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(report);
        });
    }

    @Override
    public int getItemCount() {
        return reportList.size();
    }

    public static class ReportViewHolder extends RecyclerView.ViewHolder {
        TextView tvRoom, tvTitle, tvDesc, tvSender, tvStatus;

        public ReportViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRoom = itemView.findViewById(R.id.tvReportRoom);
            tvTitle = itemView.findViewById(R.id.tvReportTitle);
            tvDesc = itemView.findViewById(R.id.tvReportDesc);
            tvSender = itemView.findViewById(R.id.tvReportSender);
            tvStatus = itemView.findViewById(R.id.tvReportStatus);
        }
    }
}