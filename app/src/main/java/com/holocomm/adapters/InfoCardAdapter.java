package com.holocomm.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.holocomm.databinding.ItemInfoCardBinding;
import com.holocomm.models.InfoCard;
import java.util.List;

public class InfoCardAdapter extends RecyclerView.Adapter<InfoCardAdapter.ViewHolder> {

    private List<InfoCard> cards;

    public InfoCardAdapter(List<InfoCard> cards) {
        this.cards = cards;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemInfoCardBinding binding = ItemInfoCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        InfoCard card = cards.get(position);
        holder.binding.tvIcon.setText(card.icon);
        holder.binding.tvTitle.setText(card.title);
        holder.binding.tvDetail.setText(card.detail);
        
        try {
            holder.binding.vAccent.setBackgroundColor(Color.parseColor(card.accentColor));
        } catch (Exception e) {
            holder.binding.vAccent.setBackgroundColor(Color.parseColor("#00E5FF"));
        }
    }

    @Override
    public int getItemCount() {
        return cards.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ItemInfoCardBinding binding;

        ViewHolder(ItemInfoCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
