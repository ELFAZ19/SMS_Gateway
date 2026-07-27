package com.elfaz19.smsgateway.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.elfaz19.smsgateway.database.entities.LogEntity;
import com.elfaz19.smsgateway.databinding.ItemLogBinding;
import com.elfaz19.smsgateway.utils.DateTimeUtils;

import java.util.ArrayList;
import java.util.List;

public class LogAdapter extends RecyclerView.Adapter<LogAdapter.ViewHolder> {

    public interface OnLogClickListener {
        void onLogClick(LogEntity log);
    }

    private List<LogEntity> logs = new ArrayList<>();
    private OnLogClickListener listener;

    public void setOnLogClickListener(OnLogClickListener listener) {
        this.listener = listener;
    }

    public void setLogs(List<LogEntity> logs) {
        this.logs = logs != null ? logs : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemLogBinding binding = ItemLogBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false
        );
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        LogEntity log = logs.get(position);

        holder.binding.tvLogSender.setText((log.getDirection() != null ? "[" + log.getDirection() + "] " : "") + log.getSender());
        holder.binding.tvLogMessage.setText(log.getMessage());
        holder.binding.tvLogStatus.setText(log.getStatus());
        holder.binding.tvLogTime.setText(DateTimeUtils.formatDisplay(log.getTimestamp()));
        holder.binding.tvLogDetails.setText(log.getDetails() != null ? log.getDetails() : "");

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onLogClick(log);
            }
        });
    }

    @Override
    public int getItemCount() {
        return logs.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemLogBinding binding;

        ViewHolder(ItemLogBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
