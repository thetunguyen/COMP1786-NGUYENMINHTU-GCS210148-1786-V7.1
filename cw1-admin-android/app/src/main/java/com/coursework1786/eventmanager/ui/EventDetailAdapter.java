package com.coursework1786.eventmanager.ui;

import android.content.Intent;
import android.net.Uri;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.coursework1786.eventmanager.R;
import com.coursework1786.eventmanager.data.Event;
import com.coursework1786.eventmanager.data.Session;
import com.coursework1786.eventmanager.databinding.ItemEventHeaderBinding;
import com.coursework1786.eventmanager.databinding.ItemSessionBinding;
import com.coursework1786.eventmanager.util.Dates;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class EventDetailAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_SESSION = 1;

    public interface HeaderListener {
        void onAddSession();

        void onSessionSearch(String query);
    }

    public interface SessionListener {
        void onSessionClick(Session session);

        void onDeleteSession(Session session);
    }

    private final List<Session> allSessions = new ArrayList<>();
    private final List<Session> visibleSessions = new ArrayList<>();
    private String queryText = "";
    private String query = "";
    private Event event;
    private HeaderListener headerListener;
    private SessionListener sessionListener;

    public void setHeaderListener(HeaderListener listener) {
        this.headerListener = listener;
    }

    public void setSessionListener(SessionListener listener) {
        this.sessionListener = listener;
    }

    public void setEvent(Event event) {
        this.event = event;
        notifyItemChanged(0);
    }

    public void setSessions(List<Session> sessions) {
        allSessions.clear();
        if (sessions != null) {
            allSessions.addAll(sessions);
        }
        applyFilter();
    }

    public void setQuery(String value) {
        queryText = value == null ? "" : value;
        query = queryText.toLowerCase(Locale.ROOT);
        applyFilter();
    }

    private void applyFilter() {
        visibleSessions.clear();
        for (Session session : allSessions) {
            if (query.isEmpty()
                    || contains(session.getName(), query)
                    || contains(session.getDescription(), query)) {
                visibleSessions.add(session);
            }
        }
        notifyDataSetChanged();
    }

    private static boolean contains(String value, String query) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(query);
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_HEADER) {
            return new HeaderHolder(ItemEventHeaderBinding.inflate(inflater, parent, false));
        }
        return new SessionHolder(ItemSessionBinding.inflate(inflater, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof HeaderHolder) {
            ((HeaderHolder) holder).bind(event);
        } else {
            ((SessionHolder) holder).bind(visibleSessions.get(position - 1));
        }
    }

    @Override
    public int getItemCount() {
        return 1 + visibleSessions.size();
    }

    @Override
    public int getItemViewType(int position) {
        return position == 0 ? TYPE_HEADER : TYPE_SESSION;
    }

    class HeaderHolder extends RecyclerView.ViewHolder {
        private final ItemEventHeaderBinding binding;

        HeaderHolder(ItemEventHeaderBinding binding) {
            super(binding.getRoot());
            this.binding = binding;

            binding.sessionSearchInput.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable s) {
                    if (headerListener != null) {
                        headerListener.onSessionSearch(s == null ? "" : s.toString());
                    }
                }
            });

            binding.btnAddSession.setOnClickListener(v -> {
                if (headerListener != null) {
                    headerListener.onAddSession();
                }
            });
        }

        void bind(Event current) {
            if (current == null) {
                return;
            }
            Event event = current;
            binding.tvDetailName.setText(event.getName());
            binding.tvDetailDate.setText(Dates.toDisplay(event.getDate()));
            binding.tvDetailType.setText(event.getType() == null ? "" : event.getType().getLabel());
            binding.tvDetailLocation.setText(event.getLocation());
            binding.tvDetailOrganiser.setText("Organiser: " + event.getOrganiser());

            boolean hasDescription = !TextUtils.isEmpty(event.getDescription());
            binding.tvDetailDescription.setVisibility(hasDescription ? View.VISIBLE : View.GONE);
            binding.tvDetailDescription.setText(event.getDescription());

            if (TextUtils.isEmpty(event.getEmail())) {
                binding.tvDetailEmail.setVisibility(View.GONE);
            } else {
                binding.tvDetailEmail.setVisibility(View.VISIBLE);
                binding.tvDetailEmail.setText("Email: " + event.getEmail());
            }

            if (TextUtils.isEmpty(event.getPhone())) {
                binding.tvDetailPhone.setVisibility(View.GONE);
            } else {
                binding.tvDetailPhone.setVisibility(View.VISIBLE);
                binding.tvDetailPhone.setText("Phone: " + event.getPhone());
                binding.tvDetailPhone.setOnClickListener(v -> itemView.getContext().startActivity(
                        new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + event.getPhone()))));
            }

            binding.tvDetailSync.setText(event.isSynced() ? R.string.synced : R.string.sync_pending);
            binding.tvDetailSync.setTextColor(androidx.core.content.ContextCompat.getColor(
                    itemView.getContext(), event.isSynced() ? R.color.success : R.color.warning));

            binding.tvSessionCount.setText(itemView.getContext().getResources()
                    .getQuantityString(R.plurals.session_count, allSessions.size(), allSessions.size()));
            binding.tvNoSessions.setVisibility(allSessions.isEmpty() ? View.VISIBLE : View.GONE);

            if (!TextUtils.equals(binding.sessionSearchInput.getText().toString(), queryText)) {
                binding.sessionSearchInput.setText(queryText);
            }
        }
    }

    class SessionHolder extends RecyclerView.ViewHolder {
        private final ItemSessionBinding binding;

        SessionHolder(ItemSessionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            binding.btnDeleteSession.setOnClickListener(v -> {
                int position = getBindingAdapterPosition();
                if (position != RecyclerView.NO_POSITION && sessionListener != null) {
                    sessionListener.onDeleteSession(visibleSessions.get(position - 1));
                }
            });
            binding.getRoot().setOnClickListener(v -> {
                int position = getBindingAdapterPosition();
                if (position != RecyclerView.NO_POSITION && sessionListener != null) {
                    sessionListener.onSessionClick(visibleSessions.get(position - 1));
                }
            });
        }

        void bind(Session session) {
            binding.tvSessionName.setText(session.getName());
            List<String> parts = new ArrayList<>();
            if (!TextUtils.isEmpty(session.getTime())) {
                parts.add(session.getTime());
            }
            if (!TextUtils.isEmpty(session.getSpeaker())) {
                parts.add(session.getSpeaker());
            }
            if (!TextUtils.isEmpty(session.getRoom())) {
                parts.add(session.getRoom());
            }
            parts.add(session.getType() == null ? "" : session.getType().getLabel());
            binding.tvSessionMeta.setText(TextUtils.join(" · ", parts));
        }
    }
}