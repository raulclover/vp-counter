package com.example.vpCounter.ui.adapters;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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

    // Each item: [playerIndex, totalScore]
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

        String medal;
        switch (position) {
            case 0:  medal = "🥇"; break;
            case 1:  medal = "🥈"; break;
            case 2:  medal = "🥉"; break;
            default: medal = (position + 1) + ".";
        }

        holder.avatar.setText(String.valueOf(playerIdx + 1));
        holder.avatar.setBackgroundTintList(
                ColorStateList.valueOf(PlayerColorUtil.getColor(playerIdx)));
        holder.place.setText(medal);
        holder.name.setText(name);
        holder.score.setText(String.valueOf(total));

        // Detail rows
        holder.detailContainer.removeAllViews();
        for (int ci = 0; ci < categories.size(); ci++) {
            String val = viewModel.getScore(ci, playerIdx);
            int catScore = val.isEmpty() ? 0 : safeInt(val);
            View row = LayoutInflater.from(holder.itemView.getContext())
                    .inflate(R.layout.item_result_detail, holder.detailContainer, false);
            ((TextView) row.findViewById(R.id.tv_cat_name)).setText(categories.get(ci));
            ((TextView) row.findViewById(R.id.tv_cat_score)).setText(String.valueOf(catScore));
            holder.detailContainer.addView(row);
        }

        // Toggle detail on click
        holder.itemView.setOnClickListener(v -> {
            boolean visible = holder.detailContainer.getVisibility() == View.VISIBLE;
            holder.detailContainer.setVisibility(visible ? View.GONE : View.VISIBLE);
            holder.tvToggle.setText(visible ? "▼ Подробно" : "▲ Свернуть");
        });
    }

    private int safeInt(String s) {
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return 0; }
    }

    @Override
    public int getItemCount() { return rankedItems.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView avatar, place, name, score, tvToggle;
        LinearLayout detailContainer;
        ViewHolder(View v) {
            super(v);
            avatar = v.findViewById(R.id.tv_avatar);
            place = v.findViewById(R.id.tv_place);
            name = v.findViewById(R.id.tv_name);
            score = v.findViewById(R.id.tv_score);
            tvToggle = v.findViewById(R.id.tv_toggle);
            detailContainer = v.findViewById(R.id.container_detail);
        }
    }
}
