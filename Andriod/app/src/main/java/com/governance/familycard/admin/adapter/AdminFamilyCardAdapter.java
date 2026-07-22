package com.governance.familycard.admin.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.governance.R;
import com.governance.familycard.model.FamilyCard;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class AdminFamilyCardAdapter extends RecyclerView.Adapter<AdminFamilyCardAdapter.ViewHolder> {

    public interface Listener {
        void onApprove(FamilyCard card);
        void onReject(FamilyCard card);
        void onDownloadPdf(FamilyCard card);
        void onViewDetail(FamilyCard card);
    }

    private final List<FamilyCard> cards;
    private final Listener listener;

    public AdminFamilyCardAdapter(List<FamilyCard> cards, Listener listener) {
        this.cards = cards;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_familycard, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FamilyCard card = cards.get(position);

        holder.itemView.setOnClickListener(v -> listener.onViewDetail(card));
        holder.tvHolderName.setText(card.getHolderName() != null ? card.getHolderName() : "-");

        String nid = card.getNid() != null ? card.getNid() : "-";
        String cardNo = card.getCardNo() != null ? card.getCardNo() : "-";
        holder.tvMeta.setText("NID: " + nid + "  •  কার্ড: " + cardNo);

        StringBuilder addr = new StringBuilder();
        if (card.getWard() != null && !card.getWard().isEmpty()) addr.append("Ward ").append(card.getWard());
        if (card.getUnionName() != null && !card.getUnionName().isEmpty()) {
            if (addr.length() > 0) addr.append(", ");
            addr.append(card.getUnionName());
        }
        if (card.getUpazila() != null && !card.getUpazila().isEmpty()) {
            if (addr.length() > 0) addr.append(", ");
            addr.append(card.getUpazila());
        }
        holder.tvAddress.setText(addr.length() > 0 ? addr.toString() : "-");

        String status = card.getStatus() != null ? card.getStatus() : "Pending";
        holder.tvStatus.setText(status);

        switch (status) {
            case "Approved":
                holder.tvStatus.setTextColor(holder.itemView.getResources().getColor(R.color.success_green));
                holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_active);
                holder.layoutActions.setVisibility(View.GONE);
                holder.tvRejectionReason.setVisibility(View.GONE);
                holder.btnDownloadPdf.setVisibility(View.VISIBLE);
                break;
            case "Rejected":
                holder.tvStatus.setTextColor(holder.itemView.getResources().getColor(R.color.error_red));
                holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_rejected);
                holder.layoutActions.setVisibility(View.GONE);
                holder.btnDownloadPdf.setVisibility(View.GONE);
                if (card.getRejectionReason() != null && !card.getRejectionReason().isEmpty()) {
                    holder.tvRejectionReason.setText("Reason: " + card.getRejectionReason());
                    holder.tvRejectionReason.setVisibility(View.VISIBLE);
                } else {
                    holder.tvRejectionReason.setVisibility(View.GONE);
                }
                break;
            default:
                holder.tvStatus.setText("Pending");
                holder.tvStatus.setTextColor(holder.itemView.getResources().getColor(R.color.warning_orange));
                holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_pending);
                holder.layoutActions.setVisibility(View.VISIBLE);
                holder.tvRejectionReason.setVisibility(View.GONE);
                holder.btnDownloadPdf.setVisibility(View.GONE);
        }

        holder.btnApprove.setOnClickListener(v -> listener.onApprove(card));
        holder.btnReject.setOnClickListener(v -> listener.onReject(card));
        holder.btnDownloadPdf.setOnClickListener(v -> listener.onDownloadPdf(card));
    }

    @Override
    public int getItemCount() {
        return cards.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvHolderName, tvMeta, tvAddress, tvStatus, tvRejectionReason;
        View layoutActions;
        MaterialButton btnApprove, btnReject, btnDownloadPdf;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvHolderName      = itemView.findViewById(R.id.tvHolderName);
            tvMeta            = itemView.findViewById(R.id.tvMeta);
            tvAddress         = itemView.findViewById(R.id.tvAddress);
            tvStatus          = itemView.findViewById(R.id.tvStatus);
            tvRejectionReason = itemView.findViewById(R.id.tvRejectionReason);
            layoutActions     = itemView.findViewById(R.id.layoutActions);
            btnApprove        = itemView.findViewById(R.id.btnApprove);
            btnReject         = itemView.findViewById(R.id.btnReject);
            btnDownloadPdf    = itemView.findViewById(R.id.btnDownloadPdf);
        }
    }
}
