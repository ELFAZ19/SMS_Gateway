package com.elfaz19.smsgateway.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.elfaz19.smsgateway.database.entities.WhitelistEntity;
import com.elfaz19.smsgateway.databinding.ItemWhitelistBinding;
import com.elfaz19.smsgateway.utils.DateTimeUtils;

import java.util.ArrayList;
import java.util.List;

public class WhitelistAdapter extends RecyclerView.Adapter<WhitelistAdapter.ViewHolder> implements Filterable {

    private List<WhitelistEntity> fullList = new ArrayList<>();
    private List<WhitelistEntity> filteredList = new ArrayList<>();
    private final OnItemActionListener listener;

    public interface OnItemActionListener {
        void onToggleEnabled(WhitelistEntity entity, boolean enabled);
        void onEdit(WhitelistEntity entity);
        void onDelete(WhitelistEntity entity);
    }

    public WhitelistAdapter(OnItemActionListener listener) {
        this.listener = listener;
    }

    public void setList(List<WhitelistEntity> list) {
        this.fullList = list != null ? new ArrayList<>(list) : new ArrayList<>();
        this.filteredList = new ArrayList<>(fullList);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemWhitelistBinding binding = ItemWhitelistBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        WhitelistEntity item = filteredList.get(position);

        String name = item.getName();
        String phone = item.getPhone();
        String initial = (name != null && !name.isEmpty()) ? name.substring(0, 1).toUpperCase() : "#";

        holder.binding.tvAvatar.setText(initial);
        holder.binding.tvName.setText(name);
        holder.binding.tvPhone.setText(phone);
        holder.binding.switchEnabled.setChecked(item.isEnabled());

        if (item.getLastReceivedAt() > 0) {
            holder.binding.tvLastReceived.setText("Last active: " + DateTimeUtils.formatDisplay(item.getLastReceivedAt()));
        } else {
            holder.binding.tvLastReceived.setText("Last active: Never");
        }

        holder.binding.switchEnabled.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (listener != null) {
                listener.onToggleEnabled(item, isChecked);
            }
        });

        holder.binding.btnEdit.setOnClickListener(v -> {
            if (listener != null) listener.onEdit(item);
        });

        holder.binding.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onDelete(item);
        });
    }

    @Override
    public int getItemCount() {
        return filteredList.size();
    }

    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence constraint) {
                String query = constraint != null ? constraint.toString().toLowerCase().trim() : "";
                List<WhitelistEntity> results = new ArrayList<>();

                if (query.isEmpty()) {
                    results.addAll(fullList);
                } else {
                    for (WhitelistEntity item : fullList) {
                        if ((item.getName() != null && item.getName().toLowerCase().contains(query)) ||
                                (item.getPhone() != null && item.getPhone().contains(query))) {
                            results.add(item);
                        }
                    }
                }

                FilterResults filterResults = new FilterResults();
                filterResults.values = results;
                return filterResults;
            }

            @SuppressWarnings("unchecked")
            @Override
            protected void publishResults(CharSequence constraint, FilterResults results) {
                filteredList = (List<WhitelistEntity>) results.values;
                notifyDataSetChanged();
            }
        };
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemWhitelistBinding binding;

        ViewHolder(ItemWhitelistBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
