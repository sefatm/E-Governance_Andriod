package com.governance.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.governance.R;
import com.governance.model.Election;
import com.google.android.material.button.MaterialButton;
import java.util.List;

public class ElectionAdapter extends RecyclerView.Adapter<ElectionAdapter.ViewHolder> {

    public interface OnElectionClick {
        void onVoteClick(Election election);
        void onResultClick(Election election);
        void onNomineeClick(Election election);
    }

    private final List<Election>   items;
    private final OnElectionClick  listener;

    public ElectionAdapter(List<Election> items, OnElectionClick listener) {
        this.items    = items;
        this.listener = listener;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_election, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Election e = items.get(position);
        h.tvName.setText(e.getName());
        h.tvType.setText(e.getType() + " · " + e.getArea());
        h.tvDates.setText(e.getStartDate() + " — " + e.getEndDate());

        String status = e.getStatus() != null ? e.getStatus().toUpperCase() : "UPCOMING";
        h.tvStatus.setText(status);

        boolean isActive = status.equals("ACTIVE");
        boolean isCompleted = status.equals("COMPLETED");

        h.tvStatus.setTextColor(isActive ? Color.parseColor("#4CAF50") : Color.parseColor("#4A9EFF"));

        // Vote Button Logic
        if (isActive) {
            h.btnVote.setVisibility(View.VISIBLE);
            h.btnVote.setEnabled(true);
            h.btnVote.setText("Vote Now");
            h.btnVote.setOnClickListener(v -> listener.onVoteClick(e));
        } else if (status.equals("UPCOMING")) {
            h.btnVote.setVisibility(View.VISIBLE);
            h.btnVote.setEnabled(false);
            h.btnVote.setText("Upcoming");
        } else {
            h.btnVote.setVisibility(View.GONE);
        }

        // Result Button Logic
        if (isCompleted) {
            h.btnResult.setVisibility(View.VISIBLE);
            h.btnResult.setOnClickListener(v -> listener.onResultClick(e));
        } else {
            h.btnResult.setVisibility(View.GONE);
        }

        // Apply as Nominee — only while the election hasn't started yet
        boolean isUpcoming = status.equals("UPCOMING");
        if (isUpcoming) {
            h.btnApplyNominee.setVisibility(View.VISIBLE);
            h.btnApplyNominee.setOnClickListener(v -> listener.onNomineeClick(e));
        } else {
            h.btnApplyNominee.setVisibility(View.GONE);
        }
    }

    @Override public int getItemCount() { return items.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView       tvName, tvType, tvDates, tvStatus;
        MaterialButton btnVote, btnResult, btnApplyNominee;
        ViewHolder(@NonNull View v) {
            super(v);
            tvName   = v.findViewById(R.id.tvElectionName);
            tvType   = v.findViewById(R.id.tvElectionType);
            tvDates  = v.findViewById(R.id.tvDates);
            tvStatus = v.findViewById(R.id.tvStatus);
            btnVote  = v.findViewById(R.id.btnVote);
            btnResult= v.findViewById(R.id.btnViewResult);
            btnApplyNominee = v.findViewById(R.id.btnApplyNominee);
        }
    }
}
