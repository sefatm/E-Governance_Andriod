package com.governance.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.governance.R;
import com.governance.api.RetrofitClient;
import com.governance.model.Nominee;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import java.util.List;

public class CandidateAdapter extends RecyclerView.Adapter<CandidateAdapter.ViewHolder> {

    public interface OnCandidateSelect { void onSelect(Nominee nominee); }

    private final List<Nominee>      items;
    private final OnCandidateSelect  listener;
    private int selectedPosition = -1;

    public CandidateAdapter(List<Nominee> items, OnCandidateSelect listener) {
        this.items    = items;
        this.listener = listener;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_candidate, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Nominee c = items.get(position);

        h.tvName.setText(c.getName());
        h.tvParty.setText(c.getParty());
        h.tvSymbol.setText(c.getSymbol() != null ? c.getSymbol() : "—");

        // Load photo with Glide
        if (c.getSymbolFileUrl() != null && !c.getSymbolFileUrl().isEmpty()) {
            Glide.with(h.ivPhoto.getContext())
                 .load(RetrofitClient.BASE_URL + c.getSymbolFileUrl())
                 .override(200, 200) // Downsample large photos to prevent Canvas crashes
                 .circleCrop()
                 .placeholder(R.drawable.ic_user)
                 .into(h.ivPhoto);
        } else {
            h.ivPhoto.setImageResource(R.drawable.ic_user);
        }

        // Highlight selected card
        boolean isSelected = (selectedPosition == position);
        h.cvCard.setStrokeColor(isSelected
            ? Color.parseColor("#1A6EF5")
            : Color.parseColor("#1E3A5F"));
        h.cvCard.setStrokeWidth(isSelected ? 3 : 1);
        h.btnSelect.setText(isSelected ? "Selected ✓" : "Select");
        h.btnSelect.setBackgroundColor(isSelected
            ? Color.parseColor("#1A6EF5")
            : Color.TRANSPARENT);

        h.btnSelect.setOnClickListener(v -> {
            int pos = h.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;

            int prev = selectedPosition;
            selectedPosition = pos;
            notifyItemChanged(prev);
            notifyItemChanged(selectedPosition);
            listener.onSelect(items.get(selectedPosition));
        });

        h.cvCard.setOnClickListener(v -> h.btnSelect.performClick());
    }

    @Override public int getItemCount() { return items.size(); }

    public Nominee getSelectedCandidate() {
        if (selectedPosition != -1 && selectedPosition < items.size()) {
            return items.get(selectedPosition);
        }
        return null;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cvCard;
        ImageView        ivPhoto;
        TextView         tvName, tvParty, tvSymbol;
        MaterialButton   btnSelect;

        ViewHolder(@NonNull View v) {
            super(v);
            cvCard    = v.findViewById(R.id.cvCandidate);
            ivPhoto   = v.findViewById(R.id.ivCandidatePhoto);
            tvName    = v.findViewById(R.id.tvCandidateName);
            tvParty   = v.findViewById(R.id.tvParty);
            tvSymbol  = v.findViewById(R.id.tvSymbol);
            btnSelect = v.findViewById(R.id.btnSelect);
        }
    }
}
