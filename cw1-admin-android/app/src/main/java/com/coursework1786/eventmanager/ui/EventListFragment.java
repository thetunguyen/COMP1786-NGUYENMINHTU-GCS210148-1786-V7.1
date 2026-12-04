package com.coursework1786.eventmanager.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.coursework1786.eventmanager.R;
import com.coursework1786.eventmanager.data.EventCriteria;
import com.coursework1786.eventmanager.data.EventRepository;
import com.coursework1786.eventmanager.data.EventSummary;
import com.coursework1786.eventmanager.databinding.FragmentEventListBinding;
import com.coursework1786.eventmanager.sync.SyncManager;
import com.coursework1786.eventmanager.sync.SyncScheduler;

import java.util.List;

public class EventListFragment extends Fragment implements EventListAdapter.OnItemClickListener {

    private FragmentEventListBinding binding;
    private EventListAdapter adapter;
    private final MutableLiveData<EventCriteria> criteria =
            new MutableLiveData<>(EventCriteria.empty());
    private EventCriteria currentCriteria = EventCriteria.empty();
    private String query = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                            @Nullable Bundle savedInstanceState) {
        binding = FragmentEventListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        EventRepository repository = EventRepository.get(requireContext());
        adapter = new EventListAdapter();
        adapter.setOnItemClickListener(this);
        binding.recyclerEvents.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerEvents.setAdapter(adapter);

        binding.toolbar.inflateMenu(R.menu.menu_main_list);
        binding.toolbar.setOnMenuItemClickListener(this::onToolbarMenuItem);

        binding.searchInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                query = s == null ? "" : s.toString().trim();
                applyCriteria();
            }
        });

        binding.fabAdd.setOnClickListener(v ->
                EventEditDialog.newEvent().show(getParentFragmentManager(), "event-edit"));

        LiveData<List<EventSummary>> events =
                Transformations.switchMap(criteria, repository::search);
        events.observe(getViewLifecycleOwner(), summaries -> {
            adapter.setSummaries(summaries);
            boolean empty = summaries.isEmpty();
            boolean filtered = !query.isEmpty()
                    || !currentCriteria.dateFrom.isEmpty()
                    || !currentCriteria.dateTo.isEmpty()
                    || !currentCriteria.organiser.isEmpty()
                    || currentCriteria.type != null;

            binding.recyclerEvents.setVisibility(empty ? View.GONE : View.VISIBLE);
            binding.emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
            binding.emptyTitle.setText(filtered ? R.string.empty_search_title : R.string.empty_title);
            binding.emptyMessage.setText(filtered ? R.string.empty_search_message : R.string.empty_message);
            binding.tvResultCount.setText(getString(R.string.filter_results, summaries.size()));
        });

        repository.getPendingCount().observe(getViewLifecycleOwner(), count -> {
            int pending = count == null ? 0 : count;
            binding.tvSyncStatus.setText(pending == 0
                    ? getString(R.string.all_changes_synced)
                    : getString(R.string.pending_changes, pending));
        });
    }

    private void applyCriteria() {
        EventCriteria updated = new EventCriteria(query,
                currentCriteria.dateFrom,
                currentCriteria.dateTo,
                currentCriteria.organiser,
                currentCriteria.type);
        currentCriteria = updated;
        criteria.setValue(updated);
    }

    private void showFilters() {
        FilterDialog dialog = new FilterDialog(currentCriteria);
        dialog.setOnApplyListener(updated -> {
            currentCriteria = updated;
            query = updated.query;
            binding.searchInput.setText(updated.query);
            applyCriteria();
        });
        dialog.show(getParentFragmentManager(), "filter");
    }

    private void syncNow() {
        SyncManager.syncAsync(requireContext(), (success, message) -> {
            if (success) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(requireContext(), R.string.sync_failed, Toast.LENGTH_LONG).show();
                SyncScheduler.syncNow(requireContext());
            }
        });
    }

    private boolean onToolbarMenuItem(MenuItem item) {
        if (item.getItemId() == R.id.action_filter) {
            showFilters();
            return true;
        }
        if (item.getItemId() == R.id.action_sync) {
            syncNow();
            return true;
        }
        if (item.getItemId() == R.id.action_settings) {
            new SettingsDialog().show(getParentFragmentManager(), "settings");
            return true;
        }
        return false;
    }

    @Override
    public void onEventClick(EventSummary event) {
        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, EventDetailFragment.newInstance(event.id))
                .addToBackStack("event-detail")
                .commit();
    }
}