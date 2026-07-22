package com.governance.familycard.admin.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.governance.R;
import com.governance.familycard.model.TcbStock;

import java.util.List;
import java.util.Locale;

public class TcbStockAdapter extends RecyclerView.Adapter<TcbStockAdapter.ViewHolder> {

    private final List<TcbStock> stocks;

    public TcbStockAdapter(List<TcbStock> stocks) {
        this.stocks = stocks;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_tcb_stock, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TcbStock s = stocks.get(position);

        holder.tvBatchLabel.setText(s.getBatchLabel() != null ? s.getBatchLabel() : "-");
        holder.tvWardCycle.setText("Ward " + (s.getWard() != null ? s.getWard() : "-") + " • " + (s.getCycleMonth() != null ? s.getCycleMonth() : "-"));

        holder.tvItems.setText(
                "Oil: " + fmt(s.getOilLitre()) + " L  •  Rice: " + fmt(s.getRiceKg()) + " KG  •  Pulse: " + fmt(s.getLentilKg())
                        + " KG  •  Sugar: " + fmt(s.getSugarKg()) + " KG  •  Cash: ৳" + fmt(s.getCashAmount()));

        holder.tvProgress.setText("Distributed: " + s.getDistributed() + " / " + s.getTotalCards() + " Cards");
    }

    private String fmt(double v) {
        if (v == Math.floor(v)) {
            return String.format(Locale.US, "%.0f", v);
        }
        return String.format(Locale.US, "%.2f", v);
    }

    @Override
    public int getItemCount() {
        return stocks.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvBatchLabel, tvWardCycle, tvItems, tvProgress;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBatchLabel = itemView.findViewById(R.id.tvBatchLabel);
            tvWardCycle  = itemView.findViewById(R.id.tvWardCycle);
            tvItems      = itemView.findViewById(R.id.tvItems);
            tvProgress   = itemView.findViewById(R.id.tvProgress);
        }
    }
}
