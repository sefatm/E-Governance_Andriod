package com.governance.etender.admin.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.governance.R;
import com.governance.etender.model.ETenderAward;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AdminAwardAdapter extends RecyclerView.Adapter<AdminAwardAdapter.ViewHolder> {

    private final List<ETenderAward> awards;
    private final Map<Integer, String> tenderTitles;

    public AdminAwardAdapter(List<ETenderAward> awards, Map<Integer, String> tenderTitles) {
        this.awards = awards;
        this.tenderTitles = tenderTitles;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_award, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ETenderAward award = awards.get(position);

        holder.tvAwardedTo.setText(award.getAwardedTo() != null ? award.getAwardedTo() : "-");

        String title = tenderTitles != null ? tenderTitles.get(award.getTenderId()) : null;
        holder.tvTenderTitle.setText("Tender: " + (title != null ? title : ("#" + award.getTenderId())));

        String amount = award.getAwardedAmount() != null
                ? String.format(Locale.US, "৳ %,.0f", award.getAwardedAmount()) : "-";
        String date = award.getAwardDate() != null ? award.getAwardDate() : "-";
        holder.tvAwardInfo.setText(amount + "  •  " + date);
    }

    @Override
    public int getItemCount() {
        return awards.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvAwardedTo, tvTenderTitle, tvAwardInfo;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAwardedTo   = itemView.findViewById(R.id.tvAwardedTo);
            tvTenderTitle = itemView.findViewById(R.id.tvTenderTitle);
            tvAwardInfo   = itemView.findViewById(R.id.tvAwardInfo);
        }
    }
}
