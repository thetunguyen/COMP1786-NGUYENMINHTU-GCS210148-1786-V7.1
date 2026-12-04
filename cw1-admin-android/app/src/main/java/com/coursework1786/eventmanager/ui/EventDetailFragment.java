package com.coursework1786.eventmanager.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.coursework1786.eventmanager.R;
import com.coursework1786.eventmanager.data.Event;
import com.coursework1786.eventmanager.data.EventRepository;
import com.coursework1786.eventmanager.data.Session;
import com.coursework1786.eventmanager.data.SessionRepository;
import com.coursework1786.eventmanager.databinding.FragmentEventDetailBinding;
import com.coursework1786.eventmanager.sync.SyncScheduler;
import com.coursework1786.eventmanager.util.FileSharing;
import com.coursework1786.eventmanager.util.ScheduleExporter;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class EventDetailFragment extends Fragment
        implements EventDetailAdapter.HeaderListener, EventDetailAdapter.SessionListener {

    private static final String ARG_EVENT_ID = "eventId";

    private FragmentEventDetailBinding binding;
    private EventDetailAdapter adapter;
    private Event currentEvent;
    private List<Session> currentSessions = new ArrayList<>();
    private long eventId;

    public static EventDetailFragment newInstance(long eventId) {
        Bundle args = new Bundle();
        args.putLong(ARG_EVENT_ID, eventId);
        EventDetailFragment fragment = new EventDetailFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                            @Nullable Bundle savedInstanceState) {
        binding = FragmentEventDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        eventId = requireArguments().getLong(ARG_EVENT_ID);

        adapter = new EventDetailAdapter();
        adapter.setHeaderListener(this);
        adapter.setSessionListener(this);
        binding.recyclerDetail.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerDetail.setAdapter(adapter);

        binding.toolbar.setNavigationOnClickListener(v -> requireActivity()
                .getSupportFragmentManager().popBackStack());
        binding.toolbar.inflateMenu(R.menu.menu_main_detail);
        binding.toolbar.setOnMenuItemClickListener(this::onToolbarMenuItem);

        EventRepository.get(requireContext()).getEvent(eventId).observe(getViewLifecycleOwner(), event -> {
            currentEvent = event;
            if (event != null) {
                adapter.setEvent(event);
                binding.toolbar.setTitle(event.getName());
            }
        });

        SessionRepository.get(requireContext()).getSessions(eventId).observe(getViewLifecycleOwner(), sessions -> {
            currentSessions = sessions == null ? new ArrayList<>() : sessions;
            adapter.setSessions(currentSessions);
        });
    }

    private boolean onToolbarMenuItem(MenuItem item) {
        if (item.getItemId() == R.id.action_edit) {
            EventEditDialog.newEvent(eventId).show(getParentFragmentManager(), "event-edit");
            return true;
        }
        if (item.getItemId() == R.id.action_export) {
            exportSchedule();
            return true;
        }
        if (item.getItemId() == R.id.action_delete) {
            confirmDeleteEvent();
            return true;
        }
        return false;
    }

    @Override
    public void onAddSession() {
        SessionEditDialog.newEvent(eventId).show(getParentFragmentManager(), "session-edit");
    }

    @Override
    public void onSessionSearch(String query) {
        adapter.setQuery(query);
    }

    @Override
    public void onSessionClick(Session session) {
        SessionEditDialog.newInstance(session.getId())
                .show(getParentFragmentManager(), "session-edit");
    }

    @Override
    public void onDeleteSession(Session session) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.delete_session_title)
                .setMessage(getString(R.string.delete_session_message, session.getName()))
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) ->
                        SessionRepository.get(requireContext()).delete(session, (value, error) -> {
                            if (error != null) {
                                Toast.makeText(requireContext(), error.getMessage(), Toast.LENGTH_LONG).show();
                                return;
                            }
                            SyncScheduler.syncNow(requireContext());
                        }))
                .show();
    }

    private void confirmDeleteEvent() {
        if (currentEvent == null) {
            return;
        }
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.delete_event_title)
                .setMessage(getString(R.string.delete_event_message, currentEvent.getName()))
                .setNegativeButton(R.string.action_cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) ->
                        EventRepository.get(requireContext()).delete(eventId, (value, error) -> {
                            if (error != null) {
                                Toast.makeText(requireContext(), error.getMessage(), Toast.LENGTH_LONG).show();
                                return;
                            }
                            SyncScheduler.syncNow(requireContext());
                            requireActivity().getSupportFragmentManager().popBackStack();
                        }))
                .show();
    }

    private void exportSchedule() {
        if (currentEvent == null) {
            return;
        }
        try {
            File file = ScheduleExporter.write(requireContext(),
                    ScheduleExporter.buildIcs(currentEvent, currentSessions));
            startActivity(FileSharing.share(requireContext(), file, "text/calendar", currentEvent.getName()));
        } catch (Exception e) {
            Toast.makeText(requireContext(), R.string.export_error, Toast.LENGTH_LONG).show();
        }
    }
}