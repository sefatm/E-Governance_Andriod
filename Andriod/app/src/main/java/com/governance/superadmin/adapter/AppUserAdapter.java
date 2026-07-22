package com.governance.superadmin.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.governance.R;
import com.governance.superadmin.model.AppUserInfo;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class AppUserAdapter extends RecyclerView.Adapter<AppUserAdapter.ViewHolder> {

    public interface Listener {
        void onApprove(AppUserInfo user);
        void onReject(AppUserInfo user);
        void onChangeRole(AppUserInfo user);
        void onToggleStatus(AppUserInfo user);
        void onDelete(AppUserInfo user);
    }

    private final List<AppUserInfo> users;
    private final Listener listener;

    public AppUserAdapter(List<AppUserInfo> users, Listener listener) {
        this.users = users;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_app_user, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AppUserInfo user = users.get(position);

        holder.tvName.setText(user.getName() != null ? user.getName() : "-");
        holder.tvEmail.setText(user.getEmail() != null ? user.getEmail() : "-");
        holder.tvRole.setText("Role: " + (user.getRole() != null ? user.getRole() : "-"));

        String createdAt = user.getCreatedAt();
        holder.tvCreatedAt.setText(createdAt != null && createdAt.length() >= 10 ? createdAt.substring(0, 10) : "-");

        String status = user.getStatus() != null ? user.getStatus() : "Pending";
        holder.tvStatus.setText(status);

        switch (status) {
            case "Active":
                holder.tvStatus.setTextColor(holder.itemView.getResources().getColor(R.color.success_green));
                holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_active);
                holder.layoutPendingActions.setVisibility(View.GONE);
                holder.layoutManageActions.setVisibility(View.VISIBLE);
                holder.btnToggleStatus.setText("Deactivate");
                holder.btnToggleStatus.setTextColor(holder.itemView.getResources().getColor(R.color.warning_orange));
                holder.btnToggleStatus.setStrokeColor(android.content.res.ColorStateList.valueOf(
                        holder.itemView.getResources().getColor(R.color.warning_orange)));
                break;
            case "Inactive":
                holder.tvStatus.setTextColor(holder.itemView.getResources().getColor(R.color.error_red));
                holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_rejected);
                holder.layoutPendingActions.setVisibility(View.GONE);
                holder.layoutManageActions.setVisibility(View.VISIBLE);
                holder.btnToggleStatus.setText("Activate");
                holder.btnToggleStatus.setTextColor(holder.itemView.getResources().getColor(R.color.success_green));
                holder.btnToggleStatus.setStrokeColor(android.content.res.ColorStateList.valueOf(
                        holder.itemView.getResources().getColor(R.color.success_green)));
                break;
            default: // Pending
                holder.tvStatus.setText("Pending");
                holder.tvStatus.setTextColor(holder.itemView.getResources().getColor(R.color.warning_orange));
                holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_pending);
                holder.layoutPendingActions.setVisibility(View.VISIBLE);
                holder.layoutManageActions.setVisibility(View.GONE);
        }

        holder.btnApprove.setOnClickListener(v -> listener.onApprove(user));
        holder.btnReject.setOnClickListener(v -> listener.onReject(user));
        holder.btnChangeRole.setOnClickListener(v -> listener.onChangeRole(user));
        holder.btnToggleStatus.setOnClickListener(v -> listener.onToggleStatus(user));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(user));
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvEmail, tvRole, tvCreatedAt, tvStatus;
        View layoutPendingActions, layoutManageActions;
        MaterialButton btnApprove, btnReject, btnChangeRole, btnToggleStatus, btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName       = itemView.findViewById(R.id.tvName);
            tvEmail      = itemView.findViewById(R.id.tvEmail);
            tvRole       = itemView.findViewById(R.id.tvRole);
            tvCreatedAt  = itemView.findViewById(R.id.tvCreatedAt);
            tvStatus     = itemView.findViewById(R.id.tvStatus);
            layoutPendingActions = itemView.findViewById(R.id.layoutPendingActions);
            layoutManageActions  = itemView.findViewById(R.id.layoutManageActions);
            btnApprove      = itemView.findViewById(R.id.btnApprove);
            btnReject       = itemView.findViewById(R.id.btnReject);
            btnChangeRole   = itemView.findViewById(R.id.btnChangeRole);
            btnToggleStatus = itemView.findViewById(R.id.btnToggleStatus);
            btnDelete       = itemView.findViewById(R.id.btnDelete);
        }
    }
}
