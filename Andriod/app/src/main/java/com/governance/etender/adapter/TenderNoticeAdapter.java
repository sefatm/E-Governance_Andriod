package com.governance.etender.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.governance.R;
import com.governance.etender.model.ETenderNotice;

import java.util.List;
import java.util.Locale;

public class TenderNoticeAdapter extends RecyclerView.Adapter<TenderNoticeAdapter.ViewHolder> {

    public interface OnNoticeClick {
        void onClick(ETenderNotice notice);
    }

    private final List<ETenderNotice> notices;
    private final OnNoticeClick listener;

    public TenderNoticeAdapter(List<ETenderNotice> notices, OnNoticeClick listener) {
        this.notices = notices;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_tender_notice, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ETenderNotice notice = notices.get(position);

        String tenderLabel = holder.itemView.getContext().getString(R.string.tender_no);
        holder.tvTenderNo.setText(tenderLabel + ": " + (notice.getTenderNo() != null ? notice.getTenderNo() : "-"));
        holder.tvTitle.setText(notice.getTitle());
        holder.tvCategory.setText(notice.getCategory() != null ? notice.getCategory() : "-");
        holder.tvEndDate.setText(notice.getEndDate() != null ? notice.getEndDate() : "-");

        if (notice.getEstimatedCost() != null) {
            holder.tvEstimatedCost.setText(String.format(Locale.US, "৳ %,.0f", notice.getEstimatedCost()));
        } else {
            holder.tvEstimatedCost.setText("-");
        }

        String status = notice.getStatus() != null ? notice.getStatus() : "Open";
        holder.tvStatus.setText(status);

        int bidCount = notice.getBidCount() != null ? notice.getBidCount() : 0;
        holder.tvBidCount.setText(bidCount + " Bids");

        switch (status) {
            case "Open":
                holder.tvStatus.setTextColor(holder.itemView.getResources().getColor(R.color.success_green));
                holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_active);
                break;
            case "Closed":
                holder.tvStatus.setTextColor(holder.itemView.getResources().getColor(R.color.error_red));
                holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_rejected);
                break;
            default:
                holder.tvStatus.setTextColor(holder.itemView.getResources().getColor(R.color.info_blue));
                holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_info);
        }

        holder.itemView.setOnClickListener(v -> listener.onClick(notice));
    }

    @Override
    public int getItemCount() {
        return notices.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTenderNo, tvTitle, tvCategory, tvEndDate, tvEstimatedCost, tvStatus, tvBidCount;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTenderNo      = itemView.findViewById(R.id.tvTenderNo);
            tvTitle         = itemView.findViewById(R.id.tvTitle);
            tvCategory      = itemView.findViewById(R.id.tvCategory);
            tvEndDate       = itemView.findViewById(R.id.tvEndDate);
            tvEstimatedCost = itemView.findViewById(R.id.tvEstimatedCost);
            tvStatus        = itemView.findViewById(R.id.tvStatus);
            tvBidCount      = itemView.findViewById(R.id.tvBidCount);
        }
    }
}
