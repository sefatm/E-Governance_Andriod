package com.governance.health.admin.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.governance.R;
import com.governance.health.model.EpiChild;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class AdminEpiChildAdapter extends RecyclerView.Adapter<AdminEpiChildAdapter.ViewHolder> {

    public interface Listener {
        void onApprove(EpiChild child);
        void onClick(EpiChild child);
    }

    private final List<EpiChild> children;
    private final Listener listener;

    public AdminEpiChildAdapter(List<EpiChild> children, Listener listener) {
        this.children = children;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_epi_child, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        EpiChild child = children.get(position);

        holder.tvChildName.setText(child.getChildName() != null ? child.getChildName() : "-");

        String dob = child.getDateOfBirth() != null ? child.getDateOfBirth() : "-";
        String cardNo = child.getCardNo() != null && !child.getCardNo().isEmpty() ? child.getCardNo() : "-";
        holder.tvMeta.setText(holder.itemView.getContext().getString(R.string.meta_dob_card, dob, cardNo));

        String father = child.getFatherName() != null ? child.getFatherName() : "-";
        String phone = child.getGuardianPhone() != null ? child.getGuardianPhone() : "-";
        holder.tvGuardian.setText(holder.itemView.getContext().getString(R.string.meta_parents_mobile, father, phone));

        String status = child.getStatus() != null ? child.getStatus() : "Pending";
        holder.tvStatus.setText(status);

        if ("Approved".equalsIgnoreCase(status)) {
            holder.tvStatus.setTextColor(holder.itemView.getResources().getColor(R.color.success_green));
            holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_active);
            holder.btnApprove.setVisibility(View.GONE);
        } else {
            holder.tvStatus.setText("Pending");
            holder.tvStatus.setTextColor(holder.itemView.getResources().getColor(R.color.warning_orange));
            holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_pending);
            holder.btnApprove.setVisibility(View.VISIBLE);
        }

        holder.btnApprove.setOnClickListener(v -> listener.onApprove(child));
        holder.itemView.setOnClickListener(v -> listener.onClick(child));
    }

    @Override
    public int getItemCount() {
        return children.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvChildName, tvMeta, tvGuardian, tvStatus;
        MaterialButton btnApprove;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvChildName = itemView.findViewById(R.id.tvChildName);
            tvMeta      = itemView.findViewById(R.id.tvMeta);
            tvGuardian  = itemView.findViewById(R.id.tvGuardian);
            tvStatus    = itemView.findViewById(R.id.tvStatus);
            btnApprove  = itemView.findViewById(R.id.btnApprove);
        }
    }
}
