package com.governance.etender.admin.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.governance.R;
import com.governance.etender.model.ETenderBid;
import com.google.android.material.button.MaterialButton;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AdminBidAdapter extends RecyclerView.Adapter<AdminBidAdapter.ViewHolder> {

    public interface Listener {
        void onVerify(ETenderBid bid);
        void onAward(ETenderBid bid);
    }

    private final List<ETenderBid> bids;
    private final Map<Integer, String> tenderTitles; // tenderId -> title
    private final Listener listener;

    public AdminBidAdapter(List<ETenderBid> bids, Map<Integer, String> tenderTitles, Listener listener) {
        this.bids = bids;
        this.tenderTitles = tenderTitles;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_bid, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ETenderBid bid = bids.get(position);

        holder.tvCompanyName.setText(bid.getCompanyName() != null ? bid.getCompanyName() : "-");
        holder.tvBidderName.setText("Bidder: " + (bid.getBidderName() != null ? bid.getBidderName() : "-"));

        String title = tenderTitles != null ? tenderTitles.get(bid.getTenderId()) : null;
        holder.tvTenderTitle.setText("Tender: " + (title != null ? title : ("#" + bid.getTenderId())));

        holder.tvBidAmount.setText(bid.getBidAmount() != null
                ? String.format(Locale.US, "৳ %,.0f", bid.getBidAmount()) : "-");
        holder.tvCompletionDays.setText(bid.getCompletionDays() + " Days");
        holder.tvMobile.setText(bid.getMobile() != null ? bid.getMobile() : "-");
        holder.tvExperience.setText(bid.getExperienceYears() + " Years");

        if (Boolean.TRUE.equals(bid.getIsLowest())) {
            holder.tvLowestBadge.setVisibility(View.VISIBLE);
        } else {
            holder.tvLowestBadge.setVisibility(View.GONE);
        }

        if (Boolean.TRUE.equals(bid.getDocVerified())) {
            holder.tvDocStatus.setText("Documents: Verified ✓");
            holder.tvDocStatus.setTextColor(holder.itemView.getResources().getColor(R.color.success_green));
            holder.tvDocStatus.setBackgroundResource(R.drawable.bg_badge_active);
        } else {
            holder.tvDocStatus.setText("Documents: Not Verified");
            holder.tvDocStatus.setTextColor(holder.itemView.getResources().getColor(R.color.warning_orange));
            holder.tvDocStatus.setBackgroundResource(R.drawable.bg_badge_pending);
        }

        String status = bid.getStatus() != null ? bid.getStatus() : "Submitted";
        holder.tvBidStatus.setText(status);
        if ("Awarded".equalsIgnoreCase(status)) {
            holder.tvBidStatus.setTextColor(holder.itemView.getResources().getColor(R.color.success_green));
            holder.tvBidStatus.setBackgroundResource(R.drawable.bg_badge_active);
            holder.btnAward.setEnabled(false);
            holder.btnAward.setText("Awarded ✓");
        } else if ("Rejected".equalsIgnoreCase(status)) {
            holder.tvBidStatus.setTextColor(holder.itemView.getResources().getColor(R.color.error_red));
            holder.tvBidStatus.setBackgroundResource(R.drawable.bg_badge_rejected);
            holder.btnAward.setEnabled(true);
            holder.btnAward.setText("Award Tender");
        } else {
            holder.tvBidStatus.setTextColor(holder.itemView.getResources().getColor(R.color.info_blue));
            holder.tvBidStatus.setBackgroundResource(R.drawable.bg_badge_info);
            holder.btnAward.setEnabled(true);
            holder.btnAward.setText("Award Tender");
        }

        holder.btnVerify.setOnClickListener(v -> listener.onVerify(bid));
        holder.btnAward.setOnClickListener(v -> listener.onAward(bid));
    }

    @Override
    public int getItemCount() {
        return bids.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCompanyName, tvBidderName, tvTenderTitle, tvBidAmount, tvCompletionDays,
                tvMobile, tvExperience, tvDocStatus, tvBidStatus, tvLowestBadge;
        MaterialButton btnVerify, btnAward;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCompanyName    = itemView.findViewById(R.id.tvCompanyName);
            tvBidderName     = itemView.findViewById(R.id.tvBidderName);
            tvTenderTitle    = itemView.findViewById(R.id.tvTenderTitle);
            tvBidAmount      = itemView.findViewById(R.id.tvBidAmount);
            tvCompletionDays = itemView.findViewById(R.id.tvCompletionDays);
            tvMobile         = itemView.findViewById(R.id.tvMobile);
            tvExperience     = itemView.findViewById(R.id.tvExperience);
            tvDocStatus      = itemView.findViewById(R.id.tvDocStatus);
            tvBidStatus      = itemView.findViewById(R.id.tvBidStatus);
            tvLowestBadge    = itemView.findViewById(R.id.tvLowestBadge);
            btnVerify        = itemView.findViewById(R.id.btnVerify);
            btnAward         = itemView.findViewById(R.id.btnAward);
        }
    }
}
