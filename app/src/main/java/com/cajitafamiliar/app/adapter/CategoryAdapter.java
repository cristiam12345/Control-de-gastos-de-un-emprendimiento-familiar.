package com.cajitafamiliar.app.adapter;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.cajitafamiliar.app.R;
import com.cajitafamiliar.app.model.Category;
import com.cajitafamiliar.app.util.ValidationUtils;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    public interface OnCategoryActionListener {
        void onEdit(Category category);
        void onDelete(Category category);
    }

    private final List<Category> items = new ArrayList<>();
    private final OnCategoryActionListener listener;
    private String currencySymbol = "$";

    public CategoryAdapter(OnCategoryActionListener listener) {
        this.listener = listener;
    }

    public void setItems(List<Category> newItems, String currencySymbol) {
        this.items.clear();
        if (newItems != null) {
            this.items.addAll(newItems);
        }
        this.currencySymbol = TextUtils.isEmpty(currencySymbol) ? "$" : currencySymbol;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        Category item = items.get(position);
        holder.tvName.setText(item.getName());
        holder.tvDesc.setText(TextUtils.isEmpty(item.getDescription()) ? "Sin descripción" : item.getDescription());

        int color = parseSafeColor(item.getColorHex(),
                ContextCompat.getColor(holder.itemView.getContext(), R.color.brand_primary));
        holder.viewDot.setBackgroundTintList(ColorStateList.valueOf(color));

        String spentStr = ValidationUtils.formatCurrency(item.getTotalSpent(), currencySymbol);
        String budgetStr = ValidationUtils.formatCurrency(item.getMonthlyBudget(), currencySymbol);
        holder.tvSpentBudget.setText("Gastado: " + spentStr + " / " + budgetStr);

        int percent = 0;
        if (item.getMonthlyBudget() > 0) {
            percent = (int) Math.round((item.getTotalSpent() / item.getMonthlyBudget()) * 100.0);
        }
        holder.progress.setMax(100);
        holder.progress.setProgress(Math.min(percent, 100));

        if (item.isOverBudget()) {
            int coral = ContextCompat.getColor(holder.itemView.getContext(), R.color.brand_coral);
            holder.tvPercent.setText(percent + "% (Excedido)");
            holder.tvPercent.setTextColor(coral);
            holder.progress.setIndicatorColor(coral);
            holder.progress.setTrackColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.brand_coral_light));
        } else {
            holder.tvPercent.setText(percent + "% utilizado");
            holder.tvPercent.setTextColor(color);
            holder.progress.setIndicatorColor(color);
            holder.progress.setTrackColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.divider));
        }

        holder.btnEdit.setOnClickListener(v -> listener.onEdit(item));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(item));
        holder.itemView.setOnClickListener(v -> listener.onEdit(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    private int parseSafeColor(String hex, int fallback) {
        try {
            return TextUtils.isEmpty(hex) ? fallback : Color.parseColor(hex);
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        final View viewDot;
        final TextView tvName;
        final TextView tvDesc;
        final TextView tvSpentBudget;
        final TextView tvPercent;
        final LinearProgressIndicator progress;
        final ImageButton btnEdit;
        final ImageButton btnDelete;

        CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            viewDot = itemView.findViewById(R.id.viewCategoryDot);
            tvName = itemView.findViewById(R.id.tvCategoryName);
            tvDesc = itemView.findViewById(R.id.tvCategoryDesc);
            tvSpentBudget = itemView.findViewById(R.id.tvCategorySpentBudget);
            tvPercent = itemView.findViewById(R.id.tvCategoryPercent);
            progress = itemView.findViewById(R.id.progressCategory);
            btnEdit = itemView.findViewById(R.id.btnEditCategory);
            btnDelete = itemView.findViewById(R.id.btnDeleteCategory);
        }
    }
}
