package com.example.focustimer.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.focustimer.R;
import com.example.focustimer.data.AppEntry;

import java.util.List;

public class AppListAdapter extends RecyclerView.Adapter<AppListAdapter.VH> {
    private final List<AppEntry> items;
    private final LayoutInflater inflater;

    public AppListAdapter(Context ctx, List<AppEntry> items) {
        this.items = items;
        this.inflater = LayoutInflater.from(ctx);
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = inflater.inflate(R.layout.item_app, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int pos) {
        AppEntry e = items.get(pos);
        h.ivIcon.setImageDrawable(e.icon);
        // Changed from e.label to e.name to match AppEntry field
        h.tvLabel.setText(e.name);
        h.cb.setOnCheckedChangeListener(null);
        h.cb.setChecked(e.selected);
        h.cb.setOnCheckedChangeListener((buttonView, isChecked) -> e.selected = isChecked);
        h.itemView.setOnClickListener(v -> h.cb.setChecked(!h.cb.isChecked()));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class VH extends RecyclerView.ViewHolder {
        ImageView ivIcon;
        TextView tvLabel;
        CheckBox cb;

        public VH(@NonNull View v) {
            super(v);
            ivIcon = v.findViewById(R.id.ivIcon);
            tvLabel = v.findViewById(R.id.tvLabel);
            cb = v.findViewById(R.id.cbSelected);
        }
    }
}