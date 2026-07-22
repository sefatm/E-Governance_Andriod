package com.governance.evoting.admin.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.governance.R;

import java.util.List;
import java.util.Map;

public class ResultAdapter extends RecyclerView.Adapter<ResultAdapter.ViewHolder> {

    private final List<Map<String, Object>> results;

    public ResultAdapter(List<Map<String, Object>> results) {
        this.results = results;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_election_result, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Map<String, Object> r = results.get(position);

        h.tvRank.setText(String.valueOf(position + 1));

        // FIX: Backend "name" key — আগে "nomineeName" লেখা ছিল (key mismatch)
        String name = r.containsKey("name")
                ? String.valueOf(r.get("name"))
                : (r.containsKey("nomineeName") ? String.valueOf(r.get("nomineeName")) : "-");
        h.tvName.setText(name);

        h.tvParty.setText("Party: " + (r.containsKey("party")
                ? String.valueOf(r.get("party")) : "-"));

        // FIX: Backend "votes" key — আগে "voteCount" লেখা ছিল (key mismatch)
        Object votes = r.containsKey("votes") ? r.get("votes")
                     : r.containsKey("voteCount") ? r.get("voteCount") : null;
        h.tvVotes.setText(votes != null
                ? String.valueOf(((Number) votes).intValue()) + " ভোট"
                : "0 ভোট");

        // Gold badge for winner (rank 1)
        if (position == 0) {
            h.tvRank.setBackgroundResource(R.drawable.bg_badge_active);
            h.tvRank.setTextColor(h.itemView.getResources().getColor(R.color.success_green));
        } else {
            h.tvRank.setBackgroundResource(R.drawable.bg_badge_pending);
            h.tvRank.setTextColor(h.itemView.getResources().getColor(R.color.warning_orange));
        }
    }

    @Override public int getItemCount() { return results.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvRank, tvName, tvParty, tvVotes;
        ViewHolder(@NonNull View v) {
            super(v);
            tvRank  = v.findViewById(R.id.tvRank);
            tvName  = v.findViewById(R.id.tvName);
            tvParty = v.findViewById(R.id.tvParty);
            tvVotes = v.findViewById(R.id.tvVotes);
        }
    }
}
