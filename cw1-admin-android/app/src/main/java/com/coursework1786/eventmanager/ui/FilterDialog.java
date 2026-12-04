package com.coursework1786.eventmanager.ui;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.coursework1786.eventmanager.R;
import com.coursework1786.eventmanager.data.EventCriteria;
import com.coursework1786.eventmanager.data.EventType;
import com.coursework1786.eventmanager.databinding.DialogFilterBinding;
import com.coursework1786.eventmanager.util.Dates;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class FilterDialog extends DialogFragment {

    private DialogFilterBinding binding;
    private final EventCriteria current;
    private OnApplyListener listener;

    public FilterDialog(EventCriteria current) {
        this.current = current;
    }

    public void setOnApplyListener(OnApplyListener listener) {
        this.listener = listener;
    }

    public interface OnApplyListener {
        void onApply(EventCriteria criteria);
    }

    @NonNull
    @Override
    public android.app.Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        binding = DialogFilterBinding.inflate(LayoutInflater.from(requireContext()));

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle(R.string.filter_title)
                .setView(binding.getRoot())
                .create();

        setupTypeSpinner();
        binding.tilFrom.setOnClickListener(v -> pickDate(binding.etFrom, current.dateFrom));
        binding.tilTo.setOnClickListener(v -> pickDate(binding.etTo, current.dateTo));
        binding.btnClear.setOnClickListener(v -> {
            binding.etFrom.setText("");
            binding.etTo.setText("");
            binding.etOrganiser.setText("");
            binding.spinnerType.setText(getString(R.string.filter_any), false);
            apply();
        });
        binding.btnApply.setOnClickListener(v -> apply());

        Dialogs.fit(dialog);
        return dialog;
    }

    private void setupTypeSpinner() {
        List<String> labels = new ArrayList<>();
        labels.add(getString(R.string.filter_any));
        for (EventType type : EventType.values()) {
            labels.add(type.getLabel());
        }
        binding.spinnerType.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, labels));
        String selected = current.type == null ? getString(R.string.filter_any) : current.type.getLabel();
        binding.spinnerType.setText(selected, false);
    }

    private void apply() {
        String fromInput = binding.etFrom.getText() == null ? "" : binding.etFrom.getText().toString().trim();
        String toInput = binding.etTo.getText() == null ? "" : binding.etTo.getText().toString().trim();
        String organiser = binding.etOrganiser.getText() == null
                ? "" : binding.etOrganiser.getText().toString().trim();

        String from = fromInput.isEmpty() ? "" : Dates.toIso(fromInput);
        String to = toInput.isEmpty() ? "" : Dates.toIso(toInput);
        if ((fromInput.isEmpty() != from.isEmpty()) || (toInput.isEmpty() != to.isEmpty())) {
            Toast.makeText(requireContext(), R.string.filter_invalid_range, Toast.LENGTH_LONG).show();
            return;
        }
        if (!from.isEmpty() && !to.isEmpty() && from.compareTo(to) > 0) {
            Toast.makeText(requireContext(), R.string.filter_invalid_range, Toast.LENGTH_LONG).show();
            return;
        }

        String typeText = binding.spinnerType.getText() == null
                ? "" : binding.spinnerType.getText().toString().trim();
        EventType type = typeText.isEmpty() || getString(R.string.filter_any).equals(typeText)
                ? null : EventType.fromLabel(typeText);

        if (listener != null) {
            listener.onApply(new EventCriteria(current.query, from, to, organiser, type));
        }
        dismiss();
    }

    private void pickDate(TextInputEditText field, String iso) {
        Calendar selected = Calendar.getInstance();
        Calendar existing = Dates.toCalendar(iso);
        if (existing != null) {
            selected = existing;
        }
        new DatePickerDialog(requireContext(), (view, year, month, day) -> {
            Calendar picked = Calendar.getInstance();
            picked.set(year, month, day);
            field.setText(new SimpleDateFormat("dd/MM/yyyy", Locale.US).format(picked.getTime()));
        }, selected.get(Calendar.YEAR), selected.get(Calendar.MONTH), selected.get(Calendar.DAY_OF_MONTH))
                .show();
    }
}