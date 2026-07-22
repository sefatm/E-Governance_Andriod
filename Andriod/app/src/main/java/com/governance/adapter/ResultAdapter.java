package com.governance.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.governance.R;
import java.util.List;
import java.util.Map;

public class ResultAdapter extends RecyclerView.Adapter<ResultAdapter.ViewHolder> {

    private final List<Map<String, Object>> results;

    // Bar colors per rank
    private final int[] BAR_COLORS = {
        Color.parseColor("#4CAF50"), // winner — green
        Color.parseColor("#1A6EF5"), // 2nd — blue
        Color.parseColor("#FF9800"), // 3rd — orange
        Color.parseColor("#9C27B0"), // 4th — purple
        Color.parseColor("#F44336"), // 5th — red
    };

    public ResultAdapter(List<Map<String, Object>> results) {
        this.results = results;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_result, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Map<String, Object> r = results.get(position);

        String name    = String.valueOf(r.get("name"));
        int    votes   = ((Number) r.get("votes")).intValue();
        double percent = ((Number) r.get("percent")).doubleValue();

        h.tvName.setText(name);
        h.tvPercent.setText(String.format("%.1f%%", percent));
        h.tvVoteCount.setText(String.format("%,d votes", votes));

        // Color based on rank
        int color = position < BAR_COLORS.length ? BAR_COLORS[position] : BAR_COLORS[4];
        h.tvPercent.setTextColor(color);
        h.progressBar.setProgressTintList(
            android.content.res.ColorStateList.valueOf(color));
        h.progressBar.setProgress((int) Math.round(percent));
    }

    @Override public int getItemCount() { return results.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView    tvName, tvPercent, tvVoteCount;
        ProgressBar progressBar;

        ViewHolder(@NonNull View v) {
            super(v);
            tvName      = v.findViewById(R.id.tvCandidateName);
            tvPercent   = v.findViewById(R.id.tvPercent);
            tvVoteCount = v.findViewById(R.id.tvVoteCount);
            progressBar = v.findViewById(R.id.progressVote);
        }
    }
}
