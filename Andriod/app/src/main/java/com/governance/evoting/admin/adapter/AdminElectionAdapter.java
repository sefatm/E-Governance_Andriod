package com.governance.evoting.admin.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.governance.R;
import com.governance.evoting.admin.model.AdminElection;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class AdminElectionAdapter extends RecyclerView.Adapter<AdminElectionAdapter.ViewHolder> {

    public interface Listener {
        void onStatusChange(AdminElection e);
        void onResults(AdminElection e);
        void onDelete(AdminElection e);
    }

    private final List<AdminElection> list;
    private final Listener listener;

    public AdminElectionAdapter(List<AdminElection> list, Listener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_election, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        AdminElection e = list.get(position);
        h.tvName.setText(e.getName() != null ? e.getName() : "-");

        String type = e.getType() != null ? e.getType() : "-";
        String area = e.getArea() != null ? e.getArea() : "-";
        h.tvMeta.setText("Type: " + type + "  •  Area: " + area);

        String start = e.getStartDate() != null ? e.getStartDate() : "-";
        String end   = e.getEndDate()   != null ? e.getEndDate()   : "-";
        h.tvDates.setText("Start: " + start + "  •  End: " + end);

        String status = e.getStatus() != null ? e.getStatus() : "PENDING";
        h.tvStatus.setText(status);

        switch (status.toUpperCase()) {
            case "ACTIVE":
                h.tvStatus.setTextColor(color(h, R.color.success_green));
                h.tvStatus.setBackgroundResource(R.drawable.bg_badge_active);
                h.btnStatus.setText("Close");
                h.btnStatus.setTextColor(color(h, R.color.error_red));
                h.btnStatus.setStrokeColor(android.content.res.ColorStateList.valueOf(color(h, R.color.error_red)));
                break;
            case "COMPLETED":
                h.tvStatus.setTextColor(color(h, R.color.info_blue));
                h.tvStatus.setBackgroundResource(R.drawable.bg_badge_info);
                h.btnStatus.setText("Re-open");
                h.btnStatus.setTextColor(color(h, R.color.success_green));
                h.btnStatus.setStrokeColor(android.content.res.ColorStateList.valueOf(color(h, R.color.success_green)));
                break;
            default:
                h.tvStatus.setTextColor(color(h, R.color.warning_orange));
                h.tvStatus.setBackgroundResource(R.drawable.bg_badge_pending);
                h.btnStatus.setText("Activate");
                h.btnStatus.setTextColor(color(h, R.color.success_green));
                h.btnStatus.setStrokeColor(android.content.res.ColorStateList.valueOf(color(h, R.color.success_green)));
        }

        h.btnStatus.setOnClickListener(v -> listener.onStatusChange(e));
        h.btnResults.setOnClickListener(v -> listener.onResults(e));
        h.btnDelete.setOnClickListener(v -> listener.onDelete(e));
    }

    private int color(ViewHolder h, int id) {
        return h.itemView.getResources().getColor(id);
    }

    @Override public int getItemCount() { return list.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvMeta, tvDates, tvStatus;
        MaterialButton btnStatus, btnResults, btnDelete;
        ViewHolder(@NonNull View v) {
            super(v);
            tvName    = v.findViewById(R.id.tvName);
            tvMeta    = v.findViewById(R.id.tvMeta);
            tvDates   = v.findViewById(R.id.tvDates);
            tvStatus  = v.findViewById(R.id.tvStatus);
            btnStatus  = v.findViewById(R.id.btnStatus);
            btnResults = v.findViewById(R.id.btnResults);
            btnDelete  = v.findViewById(R.id.btnDelete);
        }
    }
}
