package com.governance.familycard.admin.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.governance.R;
import com.governance.familycard.model.DistributionSession;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SessionHistoryAdapter extends RecyclerView.Adapter<SessionHistoryAdapter.ViewHolder> {

    public interface LogLoader {
        void load(int sessionId, RecyclerView rvLogs, TextView tvNoLogs);
    }

    private final List<DistributionSession> sessions;
    private final LogLoader logLoader;
    private final Set<Integer> expandedPositions = new HashSet<>();

    public SessionHistoryAdapter(List<DistributionSession> sessions, LogLoader logLoader) {
        this.sessions = sessions;
        this.logLoader = logLoader;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_session_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DistributionSession session = sessions.get(position);
        boolean expanded = expandedPositions.contains(position);

        holder.tvSessionCode.setText(session.getSessionCode() != null ? session.getSessionCode() : "SES-" + session.getId());

        int scanned = session.getTotalScanned();
        String ward = session.getWard() != null ? "Ward " + session.getWard() : "-";
        String cycle = session.getCycleMonth() != null ? session.getCycleMonth() : "-";
        holder.tvSessionMeta.setText(ward + "  •  " + cycle + "  •  বিতরণ: " + scanned);

        String closed = session.getClosedAt();
        if (closed != null && closed.length() >= 16) {
            holder.tvSessionDate.setText("Closed: " + closed.substring(0, 16).replace("T", " "));
        } else if (session.getOpenedAt() != null && session.getOpenedAt().length() >= 16) {
            holder.tvSessionDate.setText("Opened: " + session.getOpenedAt().substring(0, 16).replace("T", " "));
        } else {
            holder.tvSessionDate.setText("-");
        }

        holder.layoutLogs.setVisibility(expanded ? View.VISIBLE : View.GONE);
        holder.ivExpand.setRotation(expanded ? 90f : 270f);

        holder.layoutHeader.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (expandedPositions.contains(pos)) {
                expandedPositions.remove(pos);
            } else {
                expandedPositions.add(pos);
                // Load logs when first expanded
                holder.rvLogs.setLayoutManager(new LinearLayoutManager(v.getContext()));
                logLoader.load(session.getId(), holder.rvLogs, holder.tvNoLogs);
            }
            notifyItemChanged(pos);
        });
    }

    @Override
    public int getItemCount() {
        return sessions.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        View layoutHeader, layoutLogs;
        TextView tvSessionCode, tvSessionMeta, tvSessionDate, tvNoLogs;
        ImageView ivExpand;
        RecyclerView rvLogs;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            layoutHeader   = itemView.findViewById(R.id.layoutHeader);
            layoutLogs     = itemView.findViewById(R.id.layoutLogs);
            tvSessionCode  = itemView.findViewById(R.id.tvSessionCode);
            tvSessionMeta  = itemView.findViewById(R.id.tvSessionMeta);
            tvSessionDate  = itemView.findViewById(R.id.tvSessionDate);
            tvNoLogs       = itemView.findViewById(R.id.tvNoLogs);
            ivExpand       = itemView.findViewById(R.id.ivExpand);
            rvLogs         = itemView.findViewById(R.id.rvLogs);
        }
    }
}
