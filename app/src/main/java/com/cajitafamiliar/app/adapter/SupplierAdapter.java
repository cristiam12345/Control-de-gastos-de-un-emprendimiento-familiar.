package com.cajitafamiliar.app.adapter;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.cajitafamiliar.app.R;
import com.cajitafamiliar.app.model.Supplier;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SupplierAdapter extends RecyclerView.Adapter<SupplierAdapter.SupplierViewHolder> {

    public interface OnSupplierActionListener {
        void onEdit(Supplier supplier);
        void onDelete(Supplier supplier);
    }

    private final List<Supplier> items = new ArrayList<>();
    private final OnSupplierActionListener listener;

    public SupplierAdapter(OnSupplierActionListener listener) {
        this.listener = listener;
    }

    public void setItems(List<Supplier> newItems) {
        this.items.clear();
        if (newItems != null) {
            this.items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SupplierViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_supplier, parent, false);
        return new SupplierViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SupplierViewHolder holder, int position) {
        Supplier item = items.get(position);
        String name = item.getName();
        String initial = TextUtils.isEmpty(name) ? "P" : name.substring(0, 1).toUpperCase(Locale.getDefault());
        holder.tvAvatar.setText(initial);
        holder.tvName.setText(name);
        holder.tvRubro.setText(item.getCategoryType());

        StringBuilder contact = new StringBuilder("Tel: ").append(item.getPhone());
        if (!TextUtils.isEmpty(item.getEmail())) {
            contact.append("  •  ").append(item.getEmail());
        }
        holder.tvContact.setText(contact.toString());

        holder.tvAddress.setText(TextUtils.isEmpty(item.getAddress())
                ? "Dirección no registrada"
                : item.getAddress());

        holder.tvNotes.setText(TextUtils.isEmpty(item.getNotes())
                ? "Sin notas adicionales"
                : item.getNotes());

        holder.btnEdit.setOnClickListener(v -> listener.onEdit(item));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(item));
        holder.itemView.setOnClickListener(v -> listener.onEdit(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class SupplierViewHolder extends RecyclerView.ViewHolder {
        final TextView tvAvatar;
        final TextView tvName;
        final TextView tvRubro;
        final TextView tvContact;
        final TextView tvAddress;
        final TextView tvNotes;
        final ImageButton btnEdit;
        final ImageButton btnDelete;

        SupplierViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAvatar = itemView.findViewById(R.id.tvSupplierAvatar);
            tvName = itemView.findViewById(R.id.tvSupplierName);
            tvRubro = itemView.findViewById(R.id.tvSupplierRubro);
            tvContact = itemView.findViewById(R.id.tvSupplierContact);
            tvAddress = itemView.findViewById(R.id.tvSupplierAddress);
            tvNotes = itemView.findViewById(R.id.tvSupplierNotes);
            btnEdit = itemView.findViewById(R.id.btnEditSupplier);
            btnDelete = itemView.findViewById(R.id.btnDeleteSupplier);
        }
    }
}
