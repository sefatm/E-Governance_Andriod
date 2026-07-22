package com.governance.familycard.admin.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.governance.R;
import com.governance.familycard.model.DistributionLog;

import java.util.List;
import java.util.Locale;

public class DistributionLogAdapter extends RecyclerView.Adapter<DistributionLogAdapter.ViewHolder> {

    private final List<DistributionLog> logs;

    public DistributionLogAdapter(List<DistributionLog> logs) {
        this.logs = logs;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_distribution_log, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DistributionLog log = logs.get(position);

        holder.tvHolderName.setText(log.getHolderName() != null ? log.getHolderName() : "-");
        holder.tvCardNo.setText("Card: " + (log.getCardNo() != null ? log.getCardNo() : "-"));

        StringBuilder items = new StringBuilder();
        if (log.getOilLitre() > 0) items.append("Oil: ").append(fmt(log.getOilLitre())).append(" L");
        if (log.getRiceKg() > 0) {
            if (items.length() > 0) items.append(", ");
            items.append("Rice: ").append(fmt(log.getRiceKg())).append(" KG");
        }
        if (log.getLentilKg() > 0) {
            if (items.length() > 0) items.append(", ");
            items.append("Pulse: ").append(fmt(log.getLentilKg())).append(" KG");
        }
        if (log.getSugarKg() > 0) {
            if (items.length() > 0) items.append(", ");
            items.append("Sugar: ").append(fmt(log.getSugarKg())).append(" KG");
        }
        if (log.getCashAmount() > 0) {
            if (items.length() > 0) items.append(", ");
            items.append("Cash: ৳").append(fmt(log.getCashAmount()));
        }
        holder.tvItems.setText(items.length() > 0 ? items.toString() : "-");

        String scannedAt = log.getScannedAt();
        if (scannedAt != null && scannedAt.length() >= 16) {
            holder.tvScannedAt.setText(scannedAt.substring(11, 16));
        } else {
            holder.tvScannedAt.setText("-");
        }
    }

    private String fmt(double v) {
        if (v == Math.floor(v)) {
            return String.format(Locale.US, "%.0f", v);
        }
        return String.format(Locale.US, "%.2f", v);
    }

    @Override
    public int getItemCount() {
        return logs.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvHolderName, tvCardNo, tvItems, tvScannedAt;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvHolderName = itemView.findViewById(R.id.tvHolderName);
            tvCardNo     = itemView.findViewById(R.id.tvCardNo);
            tvItems      = itemView.findViewById(R.id.tvItems);
            tvScannedAt  = itemView.findViewById(R.id.tvScannedAt);
        }
    }
}
