package com.example.vpCounter.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vpCounter.R;
import com.example.vpCounter.ui.GameViewModel;
import com.example.vpCounter.ui.PlayerColorUtil;

import java.util.ArrayList;
import java.util.List;

public class ResultAdapter extends RecyclerView.Adapter<ResultAdapter.ViewHolder> {

    private List<int[]> rankedItems = new ArrayList<>();
    private List<String> playerNames = new ArrayList<>();
    private List<String> categories = new ArrayList<>();
    private GameViewModel viewModel;

    public void update(List<int[]> ranked, List<String> players, List<String> cats, GameViewModel vm) {
        this.rankedItems = new ArrayList<>(ranked);
        this.playerNames = new ArrayList<>(players);
        this.categories = new ArrayList<>(cats);
        this.viewModel = vm;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_result, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        int[] item = rankedItems.get(position);
        int playerIdx = item[0];
        int total = item[1];
        String name = playerNames.get(playerIdx);
        int color = PlayerColorUtil.getColor(holder.itemView.getContext(),
                viewModel.getPlayerColorIndex(playerIdx));

        // Position label: accent for winner, ink_soft for others
        String placeStr = (position + 1) + ".";
        holder.tvPlace.setText(placeStr);
        holder.tvPlace.setTextColor(holder.itemView.getContext().getColor(
                position == 0 ? R.color.accent : R.color.ink_soft));

        holder.viewColorBar.getBackground().setTint(color);

        // Name: italic for winner
        holder.tvName.setText(name);
        if (position == 0) {
            holder.tvName.setTextColor(holder.itemView.getContext().getColor(R.color.ink));
        } else {
            holder.tvName.setTextColor(holder.itemView.getContext().getColor(R.color.ink));
        }

        holder.tvScore.setText(String.valueOf(total));

        // Detail rows
        holder.detailContainer.removeAllViews();
        for (int ci = 0; ci < categories.size(); ci++) {
            String val = viewModel.getScore(ci, playerIdx);
            int catScore = val.isEmpty() ? 0 : safeInt(val);
            View row = LayoutInflater.from(holder.itemView.getContext())
                    .inflate(R.layout.item_result_detail, holder.detailContainer, false);
            ((TextView) row.findViewById(R.id.tv_cat_name)).setText(categories.get(ci));
            String scoreStr = val.isEmpty() ? "—" : String.valueOf(catScore);
            ((TextView) row.findViewById(R.id.tv_cat_score)).setText(scoreStr);
            holder.detailContainer.addView(row);
        }

        // Expand toggle
        holder.ivChevron.setImageResource(R.drawable.ic_chevron_down);
        holder.detailContainer.setVisibility(View.GONE);

        holder.itemView.setOnClickListener(v -> {
            boolean visible = holder.detailContainer.getVisibility() == View.VISIBLE;
            holder.detailContainer.setVisibility(visible ? View.GONE : View.VISIBLE);
            holder.ivChevron.setImageResource(visible ? R.drawable.ic_chevron_down : R.drawable.ic_chevron_up);
        });
    }

    private int safeInt(String s) {
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return 0; }
    }

    @Override
    public int getItemCount() { return rankedItems.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvPlace, tvName, tvScore;
        View viewColorBar;
        ImageView ivChevron;
        LinearLayout detailContainer;

        ViewHolder(View v) {
            super(v);
            tvPlace = v.findViewById(R.id.tv_place);
            viewColorBar = v.findViewById(R.id.view_color_bar);
            tvName = v.findViewById(R.id.tv_name);
            tvScore = v.findViewById(R.id.tv_score);
            ivChevron = v.findViewById(R.id.iv_chevron);
            detailContainer = v.findViewById(R.id.container_detail);
        }
    }
}
