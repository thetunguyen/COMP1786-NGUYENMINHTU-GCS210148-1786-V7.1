package com.coursework1786.eventmanager.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.coursework1786.eventmanager.R;
import com.coursework1786.eventmanager.data.EventSummary;
import com.coursework1786.eventmanager.data.EventType;
import com.coursework1786.eventmanager.databinding.ItemEventBinding;
import com.coursework1786.eventmanager.util.Dates;

import java.util.ArrayList;
import java.util.List;

public class EventListAdapter extends RecyclerView.Adapter<EventListAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onEventClick(EventSummary event);
    }

    private final List<EventSummary> items = new ArrayList<>();
    private OnItemClickListener listener;

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setSummaries(List<EventSummary> summaries) {
        items.clear();
        if (summaries != null) {
            items.addAll(summaries);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemEventBinding binding = ItemEventBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        EventSummary event = items.get(position);
        holder.binding.tvName.setText(event.name);
        holder.binding.tvSub.setText(Dates.toDisplay(event.date) + " · " + EventType.from(event.type).getLabel());
        holder.binding.tvMeta.setText(event.location + " · "
                + holder.binding.getRoot().getContext().getResources()
                .getQuantityString(R.plurals.session_count, event.sessionCount, event.sessionCount));
        holder.binding.tvSync.setText(event.synced ? R.string.synced : R.string.sync_pending);
        holder.binding.tvSync.setTextColor(androidx.core.content.ContextCompat.getColor(
                holder.binding.getRoot().getContext(),
                event.synced ? R.color.success : R.color.warning));
        holder.binding.getRoot().setOnClickListener(v -> {
            if (listener != null) {
                listener.onEventClick(event);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemEventBinding binding;

        ViewHolder(ItemEventBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}