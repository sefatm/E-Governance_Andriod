package com.governance.health.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.governance.R;
import com.governance.health.model.EpiVaccinationItem;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class VaccinationAdapter extends RecyclerView.Adapter<VaccinationAdapter.ViewHolder> {

    private final List<EpiVaccinationItem> items;

    public VaccinationAdapter(List<EpiVaccinationItem> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_vaccination, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        EpiVaccinationItem item = items.get(position);

        holder.tvVaccineName.setText(item.getVaccineName() != null ? item.getVaccineName() : "-");

        String dose = item.getDoseNo() != null ? item.getDoseNo() : "-";
        String date = "Given".equalsIgnoreCase(item.getStatus()) && item.getGivenDate() != null
                ? item.getGivenDate() : item.getScheduledDate();
        
        holder.tvDoseInfo.setText(holder.itemView.getContext().getString(R.string.dose_label, dose) + "  •  " + 
                ("Given".equalsIgnoreCase(item.getStatus()) 
                        ? holder.itemView.getContext().getString(R.string.date_given_label, (date != null ? date : "-"))
                        : holder.itemView.getContext().getString(R.string.scheduled_date_label, (date != null ? date : "-"))));

        String status = item.getStatus() != null ? item.getStatus() : "Scheduled";
        holder.tvStatus.setText(translateStatus(status));

        switch (status) {
            case "Given":
                holder.tvStatus.setTextColor(holder.itemView.getResources().getColor(R.color.success_green));
                holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_active);
                holder.cvIcon.setCardBackgroundColor(holder.itemView.getResources().getColor(R.color.success_bg));
                holder.ivIcon.setColorFilter(holder.itemView.getResources().getColor(R.color.success_green));
                holder.ivIcon.setImageResource(R.drawable.ic_check_circle);
                break;
            case "Due":
            case "Missed":
                holder.tvStatus.setTextColor(holder.itemView.getResources().getColor(R.color.error_red));
                holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_rejected);
                holder.cvIcon.setCardBackgroundColor(holder.itemView.getResources().getColor(R.color.error_bg));
                holder.ivIcon.setColorFilter(holder.itemView.getResources().getColor(R.color.error_red));
                holder.ivIcon.setImageResource(R.drawable.ic_syringe);
                break;
            default:
                holder.tvStatus.setTextColor(holder.itemView.getResources().getColor(R.color.info_blue));
                holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_info);
                holder.cvIcon.setCardBackgroundColor(holder.itemView.getResources().getColor(R.color.info_bg));
                holder.ivIcon.setColorFilter(holder.itemView.getResources().getColor(R.color.info_blue));
                holder.ivIcon.setImageResource(R.drawable.ic_syringe);
        }
    }

    private String translateStatus(String status) {
        switch (status) {
            case "Given": return "Given";
            case "Due": return "Due";
            case "Missed": return "Missed";
            default: return "Scheduled";
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvVaccineName, tvDoseInfo, tvStatus;
        MaterialCardView cvIcon;
        ImageView ivIcon;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvVaccineName = itemView.findViewById(R.id.tvVaccineName);
            tvDoseInfo    = itemView.findViewById(R.id.tvDoseInfo);
            tvStatus      = itemView.findViewById(R.id.tvStatus);
            cvIcon        = itemView.findViewById(R.id.cvIcon);
            ivIcon        = itemView.findViewById(R.id.ivIcon);
        }
    }
}
