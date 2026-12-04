package com.coursework1786.eventmanager.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.coursework1786.eventmanager.R;
import com.coursework1786.eventmanager.data.AppDatabase;
import com.coursework1786.eventmanager.data.Session;
import com.coursework1786.eventmanager.data.SessionRepository;
import com.coursework1786.eventmanager.data.SessionType;
import com.coursework1786.eventmanager.databinding.DialogSessionEditBinding;
import com.coursework1786.eventmanager.sync.SyncScheduler;
import com.coursework1786.eventmanager.validation.EventValidator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class SessionEditDialog extends DialogFragment {

    private static final String ARG_SESSION_ID = "sessionId";
    private static final String ARG_EVENT_ID = "eventId";

    private DialogSessionEditBinding binding;
    private long sessionId;
    private long eventId;
    private Session draft;
    private final Executor executor = Executors.newSingleThreadExecutor();

    public static SessionEditDialog newEvent(long eventId) {
        SessionEditDialog dialog = new SessionEditDialog();
        Bundle args = new Bundle();
        args.putLong(ARG_EVENT_ID, eventId);
        dialog.setArguments(args);
        return dialog;
    }

    public static SessionEditDialog newInstance(long sessionId) {
        SessionEditDialog dialog = new SessionEditDialog();
        Bundle args = new Bundle();
        args.putLong(ARG_SESSION_ID, sessionId);
        dialog.setArguments(args);
        return dialog;
    }

    @NonNull
    @Override
    public android.app.Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        sessionId = requireArguments().getLong(ARG_SESSION_ID);
        eventId = requireArguments().getLong(ARG_EVENT_ID);
        Activity activity = requireActivity();
        binding = DialogSessionEditBinding.inflate(LayoutInflater.from(requireContext()));

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle(sessionId == 0 ? R.string.form_title_session : R.string.form_title_session_edit)
                .setView(binding.getRoot())
                .create();

        setupTypeSpinner();
        binding.tilTime.setOnClickListener(v -> pickTime(binding.etTime));
        binding.etTime.setOnClickListener(v -> pickTime(binding.etTime));
        binding.btnCancel.setOnClickListener(v -> dismiss());
        binding.btnSave.setOnClickListener(v -> onSave());

        Dialogs.fit(dialog);
        loadSession(activity);
        return dialog;
    }

    private void setupTypeSpinner() {
        ArrayAdapter<SessionType> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, SessionType.values());
        binding.spinnerType.setAdapter(adapter);
    }

    private void loadSession(Activity activity) {
        if (sessionId == 0) {
            binding.spinnerType.setText(SessionType.PRESENTATION.getLabel(), false);
            return;
        }
        executor.execute(() -> {
            Session session = AppDatabase.getInstance(requireContext().getApplicationContext())
                    .sessionDao().getById(sessionId);
            if (activity != null) {
                activity.runOnUiThread(() -> {
                    if (isAdded() && session != null) {
                        populate(session);
                    }
                });
            }
        });
    }

    private void populate(Session session) {
        binding.etName.setText(session.getName());
        binding.etTime.setText(session.getTime());
        binding.etSpeaker.setText(session.getSpeaker());
        binding.etRoom.setText(session.getRoom());
        binding.spinnerType.setText(session.getType() == null ? SessionType.PRESENTATION.getLabel()
                : session.getType().getLabel(), false);
        binding.etDescription.setText(session.getDescription());
        this.draft = session;
        if (eventId == 0) {
            eventId = session.getEventId();
        }
    }

    private void onSave() {
        String name = text(binding.etName).trim();
        String time = text(binding.etTime).trim();
        Map<String, String> errors = EventValidator.validateSession(requireContext(), name, time);
        if (!errors.isEmpty()) {
            setError(binding.etName, errors.get("name"));
            setError(binding.etTime, errors.get("time"));
            Toast.makeText(requireContext(), errors.values().iterator().next(), Toast.LENGTH_LONG).show();
            return;
        }

        long parentEventId = draft != null ? draft.getEventId() : eventId;
        if (parentEventId == 0L) {
            Toast.makeText(requireContext(), R.string.validation_session_name, Toast.LENGTH_LONG).show();
            return;
        }

        Session session = new Session();
        session.setId(sessionId);
        session.setEventId(parentEventId);
        session.setName(name);
        session.setTime(time);
        session.setSpeaker(text(binding.etSpeaker).trim());
        session.setRoom(text(binding.etRoom).trim());
        session.setType(SessionType.fromLabel(text(binding.spinnerType)));
        session.setDescription(text(binding.etDescription).trim());

        SessionRepository.get(requireContext()).save(session, (id, error) -> {
            if (error != null) {
                Toast.makeText(requireContext(), error.getMessage(), Toast.LENGTH_LONG).show();
                return;
            }
            dismiss();
            Toast.makeText(requireContext(),
                    sessionId == 0 ? R.string.session_added : R.string.session_updated,
                    Toast.LENGTH_SHORT).show();
            SyncScheduler.syncNow(requireContext());
        });
    }

    private void pickTime(TextInputEditText field) {
        Calendar calendar = Calendar.getInstance();
        String current = text(field);
        if (!current.isEmpty()) {
            String[] parts = current.split(":");
            if (parts.length == 2) {
                try {
                    calendar.set(Calendar.HOUR_OF_DAY, Integer.parseInt(parts[0]));
                    calendar.set(Calendar.MINUTE, Integer.parseInt(parts[1]));
                } catch (NumberFormatException ignored) {
                    
                }
            }
        }
        new TimePickerDialog(requireContext(), (view, hour, minute) ->
                field.setText(String.format(Locale.US, "%02d:%02d", hour, minute)),
                calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true)
                .show();
    }

    private void setError(TextInputEditText field, String message) {
        View parent = (View) field.getParent();
        if (parent instanceof TextInputLayout) {
            ((TextInputLayout) parent).setError(message);
        }
    }

    private String text(TextView field) {
        return field == null || field.getText() == null ? "" : field.getText().toString();
    }
}