package com.governance.health.admin.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.governance.R;
import com.governance.health.model.EpiVaccinationItem;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.List;

public class AdminVaccinationAdapter extends RecyclerView.Adapter<AdminVaccinationAdapter.ViewHolder> {

    public interface Listener {
        void onMarkGiven(EpiVaccinationItem item);
        void onMarkMissed(EpiVaccinationItem item);
    }

    private final List<EpiVaccinationItem> items;
    private final Listener listener;

    public AdminVaccinationAdapter(List<EpiVaccinationItem> items, Listener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_vaccination, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        EpiVaccinationItem item = items.get(position);

        holder.tvVaccineName.setText(item.getVaccineName() != null ? item.getVaccineName() : "-");

        String dose = item.getDoseNo() != null ? item.getDoseNo() : "-";
        String status = item.getStatus() != null ? item.getStatus() : "Scheduled";

        String date = "Given".equalsIgnoreCase(status) && item.getGivenDate() != null
                ? item.getGivenDate() : item.getScheduledDate();
        
        holder.tvDoseInfo.setText(holder.itemView.getContext().getString(R.string.dose_label, dose) + "  •  " + 
                ("Given".equalsIgnoreCase(status) 
                        ? holder.itemView.getContext().getString(R.string.date_given_label, (date != null ? date : "-"))
                        : holder.itemView.getContext().getString(R.string.scheduled_date_label, (date != null ? date : "-"))));

        holder.tvStatus.setText(translateStatus(status));

        switch (status) {
            case "Given":
                holder.tvStatus.setTextColor(holder.itemView.getResources().getColor(R.color.success_green));
                holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_active);
                holder.cvIcon.setCardBackgroundColor(holder.itemView.getResources().getColor(R.color.success_bg));
                holder.ivIcon.setColorFilter(holder.itemView.getResources().getColor(R.color.success_green));
                holder.ivIcon.setImageResource(R.drawable.ic_check_circle);
                holder.layoutActions.setVisibility(View.GONE);

                StringBuilder given = new StringBuilder();
                if (item.getHealthCenter() != null && !item.getHealthCenter().isEmpty())
                    given.append(holder.itemView.getContext().getString(R.string.health_center_label, item.getHealthCenter()));
                if (item.getBatchNo() != null && !item.getBatchNo().isEmpty()) {
                    if (given.length() > 0) given.append("  •  ");
                    given.append(holder.itemView.getContext().getString(R.string.batch_label, item.getBatchNo()));
                }
                if (item.getGivenBy() != null && !item.getGivenBy().isEmpty()) {
                    if (given.length() > 0) given.append("  •  ");
                    given.append(holder.itemView.getContext().getString(R.string.given_by_label, item.getGivenBy()));
                }
                if (given.length() > 0) {
                    holder.tvGivenInfo.setText(given.toString());
                    holder.tvGivenInfo.setVisibility(View.VISIBLE);
                } else {
                    holder.tvGivenInfo.setVisibility(View.GONE);
                }
                break;

            case "Missed":
                holder.tvStatus.setTextColor(holder.itemView.getResources().getColor(R.color.error_red));
                holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_rejected);
                holder.cvIcon.setCardBackgroundColor(holder.itemView.getResources().getColor(R.color.error_bg));
                holder.ivIcon.setColorFilter(holder.itemView.getResources().getColor(R.color.error_red));
                holder.ivIcon.setImageResource(R.drawable.ic_syringe);
                holder.layoutActions.setVisibility(View.GONE);
                holder.tvGivenInfo.setVisibility(View.GONE);
                break;

            default: // Scheduled / Due
                holder.tvStatus.setTextColor(holder.itemView.getResources().getColor(R.color.info_blue));
                holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_info);
                holder.cvIcon.setCardBackgroundColor(holder.itemView.getResources().getColor(R.color.info_bg));
                holder.ivIcon.setColorFilter(holder.itemView.getResources().getColor(R.color.info_blue));
                holder.ivIcon.setImageResource(R.drawable.ic_syringe);
                holder.layoutActions.setVisibility(View.VISIBLE);
                holder.tvGivenInfo.setVisibility(View.GONE);
        }

        holder.btnMarkGiven.setOnClickListener(v -> listener.onMarkGiven(item));
        holder.btnMarkMissed.setOnClickListener(v -> listener.onMarkMissed(item));
    }

    private String translateStatus(String status) {
        switch (status) {
            case "Given": return "Given";
            case "Missed": return "Missed";
            case "Due": return "Due";
            default: return "Scheduled";
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvVaccineName, tvDoseInfo, tvStatus, tvGivenInfo;
        MaterialCardView cvIcon;
        ImageView ivIcon;
        View layoutActions;
        MaterialButton btnMarkGiven, btnMarkMissed;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvVaccineName = itemView.findViewById(R.id.tvVaccineName);
            tvDoseInfo    = itemView.findViewById(R.id.tvDoseInfo);
            tvStatus      = itemView.findViewById(R.id.tvStatus);
            tvGivenInfo   = itemView.findViewById(R.id.tvGivenInfo);
            cvIcon        = itemView.findViewById(R.id.cvIcon);
            ivIcon        = itemView.findViewById(R.id.ivIcon);
            layoutActions = itemView.findViewById(R.id.layoutActions);
            btnMarkGiven  = itemView.findViewById(R.id.btnMarkGiven);
            btnMarkMissed = itemView.findViewById(R.id.btnMarkMissed);
        }
    }
}
