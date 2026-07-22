package com.governance.evoting.admin.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.governance.R;
import com.governance.evoting.admin.model.AdminNominee;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class AdminNomineeAdapter extends RecyclerView.Adapter<AdminNomineeAdapter.ViewHolder> {

    public interface Listener {
        void onApprove(AdminNominee n);
        void onReject(AdminNominee n);
        void onDelete(AdminNominee n);
    }

    private final List<AdminNominee> list;
    private final Listener listener;

    public AdminNomineeAdapter(List<AdminNominee> list, Listener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_nominee, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        AdminNominee n = list.get(position);
        h.tvName.setText(n.getName() != null ? n.getName() : "-");
        h.tvPartyArea.setText("Party: " + orDash(n.getParty()) + "  •  Area: " + orDash(n.getArea()));
        h.tvElectionType.setText("Election Type: " + orDash(n.getElectionType()) + "  •  NID: " + orDash(n.getNid()));

        String status = n.getStatus() != null ? n.getStatus() : "PENDING";
        h.tvStatus.setText(status);

        switch (status.toUpperCase()) {
            case "APPROVED":
                h.tvStatus.setTextColor(color(h, R.color.success_green));
                h.tvStatus.setBackgroundResource(R.drawable.bg_badge_active);
                h.layoutActions.setVisibility(View.GONE);
                h.tvRejectReason.setVisibility(View.GONE);
                break;
            case "REJECTED":
                h.tvStatus.setTextColor(color(h, R.color.error_red));
                h.tvStatus.setBackgroundResource(R.drawable.bg_badge_rejected);
                h.layoutActions.setVisibility(View.GONE);
                if (n.getRejectReason() != null && !n.getRejectReason().isEmpty()) {
                    h.tvRejectReason.setText("Reason: " + n.getRejectReason());
                    h.tvRejectReason.setVisibility(View.VISIBLE);
                }
                break;
            default:
                h.tvStatus.setTextColor(color(h, R.color.warning_orange));
                h.tvStatus.setBackgroundResource(R.drawable.bg_badge_pending);
                h.layoutActions.setVisibility(View.VISIBLE);
                h.tvRejectReason.setVisibility(View.GONE);
        }

        h.btnApprove.setOnClickListener(v -> listener.onApprove(n));
        h.btnReject.setOnClickListener(v -> listener.onReject(n));
        h.btnDelete.setOnClickListener(v -> listener.onDelete(n));
    }

    private String orDash(String s) { return s != null && !s.isEmpty() ? s : "-"; }
    private int color(ViewHolder h, int id) { return h.itemView.getResources().getColor(id); }
    @Override public int getItemCount() { return list.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPartyArea, tvElectionType, tvStatus, tvRejectReason;
        View layoutActions;
        MaterialButton btnApprove, btnReject, btnDelete;
        ViewHolder(@NonNull View v) {
            super(v);
            tvName         = v.findViewById(R.id.tvName);
            tvPartyArea    = v.findViewById(R.id.tvPartyArea);
            tvElectionType = v.findViewById(R.id.tvElectionType);
            tvStatus       = v.findViewById(R.id.tvStatus);
            tvRejectReason = v.findViewById(R.id.tvRejectReason);
            layoutActions  = v.findViewById(R.id.layoutActions);
            btnApprove     = v.findViewById(R.id.btnApprove);
            btnReject      = v.findViewById(R.id.btnReject);
            btnDelete      = v.findViewById(R.id.btnDelete);
        }
    }
}
