package com.governance.etender.admin.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.governance.R;
import com.governance.etender.model.ETenderNotice;
import com.google.android.material.button.MaterialButton;

import java.util.List;
import java.util.Locale;

public class AdminNoticeAdapter extends RecyclerView.Adapter<AdminNoticeAdapter.ViewHolder> {

    public interface Listener {
        void onEdit(ETenderNotice notice);
        void onToggleStatus(ETenderNotice notice);
        void onDelete(ETenderNotice notice);
        void onClick(ETenderNotice notice);
    }

    private final List<ETenderNotice> notices;
    private final Listener listener;

    public AdminNoticeAdapter(List<ETenderNotice> notices, Listener listener) {
        this.notices = notices;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_notice, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ETenderNotice notice = notices.get(position);

        holder.tvTenderNo.setText(notice.getTenderNo() != null ? notice.getTenderNo() : "-");
        holder.tvTitle.setText(notice.getTitle());

        String cost = notice.getEstimatedCost() != null
                ? String.format(Locale.US, "৳ %,.0f", notice.getEstimatedCost()) : "-";
        String end = notice.getEndDate() != null ? notice.getEndDate() : "-";
        holder.tvMeta.setText(cost + "  •  End Date: " + end);

        String status = notice.getStatus() != null ? notice.getStatus() : "Open";
        holder.tvStatus.setText(status);

        if ("Open".equalsIgnoreCase(status)) {
            holder.tvStatus.setTextColor(holder.itemView.getResources().getColor(R.color.success_green));
            holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_active);
            holder.btnToggleStatus.setText("Close");
        } else {
            holder.tvStatus.setTextColor(holder.itemView.getResources().getColor(R.color.error_red));
            holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_rejected);
            holder.btnToggleStatus.setText("Open");
        }

        holder.itemView.setOnClickListener(v -> listener.onClick(notice));
        holder.btnEdit.setOnClickListener(v -> listener.onEdit(notice));
        holder.btnToggleStatus.setOnClickListener(v -> listener.onToggleStatus(notice));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(notice));
    }

    @Override
    public int getItemCount() {
        return notices.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTenderNo, tvTitle, tvMeta, tvStatus;
        MaterialButton btnEdit, btnToggleStatus, btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTenderNo      = itemView.findViewById(R.id.tvTenderNo);
            tvTitle         = itemView.findViewById(R.id.tvTitle);
            tvMeta          = itemView.findViewById(R.id.tvMeta);
            tvStatus        = itemView.findViewById(R.id.tvStatus);
            btnEdit         = itemView.findViewById(R.id.btnEdit);
            btnToggleStatus = itemView.findViewById(R.id.btnToggleStatus);
            btnDelete       = itemView.findViewById(R.id.btnDelete);
        }
    }
}
