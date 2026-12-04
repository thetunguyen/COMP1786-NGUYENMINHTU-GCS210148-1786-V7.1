package com.coursework1786.eventmanager.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;

import com.coursework1786.eventmanager.R;
import com.coursework1786.eventmanager.data.AppDatabase;
import com.coursework1786.eventmanager.data.Event;
import com.coursework1786.eventmanager.data.EventRepository;
import com.coursework1786.eventmanager.data.EventType;
import com.coursework1786.eventmanager.databinding.DialogEventEditBinding;
import com.coursework1786.eventmanager.sync.SyncScheduler;
import com.coursework1786.eventmanager.util.Dates;
import com.coursework1786.eventmanager.validation.EventValidator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class EventEditDialog extends DialogFragment {

    private static final String ARG_EVENT_ID = "eventId";
    private static final String INPUT = "dd/MM/yyyy";

    private DialogEventEditBinding binding;
    private long eventId;
    private Event draft;
    private final Executor executor = Executors.newSingleThreadExecutor();

    public static EventEditDialog newEvent() {
        return newEvent(0L);
    }

    public static EventEditDialog newEvent(long eventId) {
        EventEditDialog dialog = new EventEditDialog();
        Bundle args = new Bundle();
        args.putLong(ARG_EVENT_ID, eventId);
        dialog.setArguments(args);
        return dialog;
    }

    @NonNull
    @Override
    public android.app.Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        eventId = requireArguments().getLong(ARG_EVENT_ID);
        Activity activity = requireActivity();
        binding = DialogEventEditBinding.inflate(LayoutInflater.from(requireContext()));

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle(eventId == 0 ? R.string.form_title_add : R.string.form_title_edit)
                .setView(binding.getRoot())
                .create();

        setupTypeSpinner();
        binding.tilDate.setOnClickListener(v -> pickDate(binding.etDate));
        binding.btnCancelForm.setOnClickListener(v -> dismiss());
        binding.btnReview.setOnClickListener(v -> onReview());
        binding.btnBackToEdit.setOnClickListener(v -> showForm());
        binding.btnConfirm.setOnClickListener(v -> onConfirm());

        Dialogs.fit(dialog);
        loadEvent(activity);
        return dialog;
    }

    private void setupTypeSpinner() {
        ArrayAdapter<EventType> adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, EventType.values());
        binding.spinnerType.setAdapter(adapter);
    }

    private void loadEvent(Activity activity) {
        if (eventId == 0) {
            binding.etDate.setText(new SimpleDateFormat(INPUT, Locale.US)
                    .format(Calendar.getInstance().getTime()));
            binding.spinnerType.setText(EventType.CONFERENCE.getLabel(), false);
            return;
        }
        executor.execute(() -> {
            Event event = AppDatabase.getInstance(requireContext().getApplicationContext())
                    .eventDao().getById(eventId);
            if (activity != null) {
                activity.runOnUiThread(() -> {
                    if (isAdded() && event != null) {
                        populate(event);
                    }
                });
            }
        });
    }

    private void populate(Event event) {
        binding.etName.setText(event.getName());
        binding.etDate.setText(Dates.toDisplay(event.getDate()));
        binding.etLocation.setText(event.getLocation());
        binding.etOrganiser.setText(event.getOrganiser());
        binding.spinnerType.setText(event.getType() == null ? EventType.CONFERENCE.getLabel()
                : event.getType().getLabel(), false);
        binding.etDescription.setText(event.getDescription());
        binding.etEmail.setText(event.getEmail());
        binding.etPhone.setText(event.getPhone());
        this.draft = event;
    }

    private void onReview() {
        clearErrors();

        String name = text(binding.etName).trim();
        String dateInput = text(binding.etDate).trim();
        String location = text(binding.etLocation).trim();
        String organiser = text(binding.etOrganiser).trim();
        String email = text(binding.etEmail).trim();
        String phone = text(binding.etPhone).trim();

        Map<String, String> errors = EventValidator.validate(requireContext(),
                name, dateInput, location, organiser, email, phone);
        if (!errors.isEmpty()) {
            setError(binding.etName, errors.get("name"));
            setError(binding.etDate, errors.get("date"));
            setError(binding.etLocation, errors.get("location"));
            setError(binding.etOrganiser, errors.get("organiser"));
            setError(binding.etEmail, errors.get("email"));
            setError(binding.etPhone, errors.get("phone"));
            binding.tvFormError.setText(errors.values().iterator().next());
            binding.tvFormError.setVisibility(View.VISIBLE);
            return;
        }

        String isoDate = Dates.toIso(dateInput);
        Event candidate = new Event();
        candidate.setId(eventId);
        candidate.setName(name);
        candidate.setDate(isoDate);
        candidate.setLocation(location);
        candidate.setOrganiser(organiser);
        candidate.setType(EventType.fromLabel(text(binding.spinnerType)));
        candidate.setDescription(text(binding.etDescription).trim());
        candidate.setEmail(email);
        candidate.setPhone(phone);

        EventRepository.get(requireContext()).checkDuplicate(name, isoDate, eventId, (duplicate, error) -> {
            if (error != null) {
                binding.tvFormError.setText(error.getMessage());
                binding.tvFormError.setVisibility(View.VISIBLE);
                return;
            }
            if (duplicate) {
                binding.tvFormError.setText(R.string.validation_duplicate);
                binding.tvFormError.setVisibility(View.VISIBLE);
                return;
            }
            draft = candidate;
            showReview();
        });
    }

    private void onConfirm() {
        if (draft == null) {
            return;
        }
        Event toSave = draft;
        final boolean wasNew = toSave.getId() == 0L;
        EventRepository.get(requireContext()).save(toSave, (id, error) -> {
            if (error != null) {
                Toast.makeText(requireContext(), error.getMessage(), Toast.LENGTH_LONG).show();
                return;
            }
            dismiss();
            Toast.makeText(requireContext(),
                    wasNew ? R.string.event_added : R.string.event_updated,
                    Toast.LENGTH_SHORT).show();
            SyncScheduler.syncNow(requireContext());
        });
    }

    private void showForm() {
        binding.formScroll.setVisibility(View.VISIBLE);
        binding.formFooter.setVisibility(View.VISIBLE);
        binding.reviewScroll.setVisibility(View.GONE);
        binding.reviewFooter.setVisibility(View.GONE);
        getDialog().setTitle(eventId == 0 ? R.string.form_title_add : R.string.form_title_edit);
    }

    private void showReview() {
        binding.formScroll.setVisibility(View.GONE);
        binding.formFooter.setVisibility(View.GONE);
        binding.reviewScroll.setVisibility(View.VISIBLE);
        binding.reviewFooter.setVisibility(View.VISIBLE);
        getDialog().setTitle(R.string.review_title);
        populateReview();
    }

    private void populateReview() {
        LinearLayout container = binding.llReview;
        container.removeAllViews();
        addRow(container, getString(R.string.event_name), draft.getName());
        addRow(container, getString(R.string.event_date), Dates.toDisplay(draft.getDate()));
        addRow(container, getString(R.string.event_location), draft.getLocation());
        addRow(container, getString(R.string.event_organiser), draft.getOrganiser());
        addRow(container, getString(R.string.event_type),
                draft.getType() == null ? "" : draft.getType().getLabel());
        addRow(container, getString(R.string.event_description), blankTo(draft.getDescription()));
        addRow(container, getString(R.string.event_email), blankTo(draft.getEmail()));
        addRow(container, getString(R.string.event_phone), blankTo(draft.getPhone()));
    }

    private void addRow(LinearLayout parent, String label, String value) {
        LinearLayout row = new LinearLayout(parent.getContext());
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, dp(8), 0, 0);

        TextView labelView = new TextView(parent.getContext());
        labelView.setText(label);
        labelView.setTextSize(12f);
        labelView.setTextColor(ContextCompat.getColor(parent.getContext(), R.color.text_secondary));

        TextView valueView = new TextView(parent.getContext());
        valueView.setText(value);
        valueView.setTextSize(16f);
        valueView.setTextColor(ContextCompat.getColor(parent.getContext(), R.color.text_primary));
        valueView.setPadding(0, dp(2), 0, 0);

        row.addView(labelView);
        row.addView(valueView);
        parent.addView(row);
    }

    private void clearErrors() {
        setError(binding.etName, null);
        setError(binding.etDate, null);
        setError(binding.etLocation, null);
        setError(binding.etOrganiser, null);
        setError(binding.etEmail, null);
        setError(binding.etPhone, null);
        binding.tvFormError.setVisibility(View.GONE);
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

    private String blankTo(String value) {
        return TextUtils.isEmpty(value) || value.trim().isEmpty()
                ? getString(R.string.review_not_provided)
                : value;
    }

    private void pickDate(TextInputEditText field) {
        String current = text(field).trim();
        Calendar selected = Calendar.getInstance();
        Calendar existing = current.isEmpty() ? null : Dates.toCalendar(Dates.toIso(current));
        if (existing != null) {
            selected = existing;
        }
        new DatePickerDialog(requireContext(), (view, year, month, day) -> {
            Calendar picked = Calendar.getInstance();
            picked.set(year, month, day);
            field.setText(new SimpleDateFormat(INPUT, Locale.US).format(picked.getTime()));
        }, selected.get(Calendar.YEAR), selected.get(Calendar.MONTH), selected.get(Calendar.DAY_OF_MONTH))
                .show();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }
}