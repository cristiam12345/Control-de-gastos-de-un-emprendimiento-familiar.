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
import com.cajitafamiliar.app.model.Expense;
import com.cajitafamiliar.app.util.ValidationUtils;

import java.util.ArrayList;
import java.util.List;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {

    public interface OnExpenseActionListener {
        void onEdit(Expense expense);
        void onDelete(Expense expense);
    }

    private final List<Expense> items = new ArrayList<>();
    private final OnExpenseActionListener listener;
    private String currencySymbol = "$";

    public ExpenseAdapter(OnExpenseActionListener listener) {
        this.listener = listener;
    }

    public void setItems(List<Expense> newItems, String currencySymbol) {
        this.items.clear();
        if (newItems != null) {
            this.items.addAll(newItems);
        }
        this.currencySymbol = TextUtils.isEmpty(currencySymbol) ? "$" : currencySymbol;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_expense, parent, false);
        return new ExpenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        Expense item = items.get(position);
        holder.tvTitle.setText(item.getTitle());
        holder.tvAmount.setText(ValidationUtils.formatCurrency(item.getAmount(), currencySymbol));
        holder.tvCategory.setText(item.getCategoryName());
        holder.tvDate.setText(item.getDate());

        int stripColor = parseSafeColor(item.getCategoryColorHex(),
                ContextCompat.getColor(holder.itemView.getContext(), R.color.brand_primary));
        holder.viewStrip.setBackgroundColor(stripColor);

        boolean isPaid = "Pagado".equalsIgnoreCase(item.getStatus());
        holder.tvStatus.setText(item.getStatus());
        if (isPaid) {
            holder.tvStatus.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.brand_success_light)));
            holder.tvStatus.setTextColor(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.brand_success));
        } else {
            holder.tvStatus.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.brand_coral_light)));
            holder.tvStatus.setTextColor(
                    ContextCompat.getColor(holder.itemView.getContext(), R.color.brand_coral));
        }

        String supplier = TextUtils.isEmpty(item.getSupplierName()) ? "Sin proveedor" : item.getSupplierName();
        holder.tvMeta.setText(supplier + "  •  " + item.getPaymentMethod());

        if (TextUtils.isEmpty(item.getNotes())) {
            holder.tvNotes.setText("Sin observaciones");
        } else {
            holder.tvNotes.setText(item.getNotes());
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

    static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        final View viewStrip;
        final TextView tvTitle;
        final TextView tvAmount;
        final TextView tvCategory;
        final TextView tvStatus;
        final TextView tvDate;
        final TextView tvMeta;
        final TextView tvNotes;
        final ImageButton btnEdit;
        final ImageButton btnDelete;

        ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            viewStrip = itemView.findViewById(R.id.viewCategoryStrip);
            tvTitle = itemView.findViewById(R.id.tvExpenseTitle);
            tvAmount = itemView.findViewById(R.id.tvExpenseAmount);
            tvCategory = itemView.findViewById(R.id.tvExpenseCategory);
            tvStatus = itemView.findViewById(R.id.tvExpenseStatus);
            tvDate = itemView.findViewById(R.id.tvExpenseDate);
            tvMeta = itemView.findViewById(R.id.tvExpenseMeta);
            tvNotes = itemView.findViewById(R.id.tvExpenseNotes);
            btnEdit = itemView.findViewById(R.id.btnEditExpense);
            btnDelete = itemView.findViewById(R.id.btnDeleteExpense);
        }
    }
}
