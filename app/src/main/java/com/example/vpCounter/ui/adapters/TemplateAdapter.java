package com.example.vpCounter.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.vpCounter.R;
import com.example.vpCounter.data.TemplateCategory;
import com.example.vpCounter.data.TemplateWithCategories;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TemplateAdapter extends RecyclerView.Adapter<TemplateAdapter.ViewHolder> {

    public interface OnClickListener {
        void onClick(TemplateWithCategories twc);
    }

    public interface OnDeleteListener {
        void onDelete(TemplateWithCategories twc);
    }

    private List<TemplateWithCategories> items = new ArrayList<>();
    private final OnClickListener clickListener;
    private final OnDeleteListener deleteListener;

    public TemplateAdapter(OnClickListener clickListener, OnDeleteListener deleteListener) {
        this.clickListener = clickListener;
        this.deleteListener = deleteListener;
    }

    public void updateList(List<TemplateWithCategories> newList) {
        items = new ArrayList<>(newList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_template, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TemplateWithCategories twc = items.get(position);
        holder.name.setText(twc.template.name);

        List<TemplateCategory> sorted = new ArrayList<>(twc.categories);
        sorted.sort(Comparator.comparingInt(c -> c.position));

        StringBuilder sb = new StringBuilder();
        int limit = Math.min(sorted.size(), 4);
        for (int i = 0; i < limit; i++) {
            if (i > 0) sb.append(" · ");
            sb.append(sorted.get(i).name);
        }
        if (sorted.size() > 4) sb.append(" +").append(sorted.size() - 4);
        holder.categories.setText(sb.toString());

        int count = twc.categories.size();
        holder.count.setText(count + " " + categoryWord(count));

        holder.itemView.setOnClickListener(v -> clickListener.onClick(twc));
        holder.btnDelete.setOnClickListener(v -> deleteListener.onDelete(twc));
    }

    @Override
    public int getItemCount() { return items.size(); }

    private String categoryWord(int n) {
        int mod100 = n % 100;
        int mod10 = n % 10;
        if (mod100 >= 11 && mod100 <= 19) return "категорий";
        if (mod10 == 1) return "категория";
        if (mod10 >= 2 && mod10 <= 4) return "категории";
        return "категорий";
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, categories, count;
        ImageButton btnDelete;
        ViewHolder(View v) {
            super(v);
            name = v.findViewById(R.id.tv_name);
            categories = v.findViewById(R.id.tv_categories);
            count = v.findViewById(R.id.tv_count);
            btnDelete = v.findViewById(R.id.btn_delete);
        }
    }
}
