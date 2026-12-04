package com.coursework1786.eventmanager;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.coursework1786.eventmanager.model.Event;
import com.coursework1786.eventmanager.model.EventType;
import com.coursework1786.eventmanager.repository.EventRepository;
import com.coursework1786.eventmanager.validation.EventValidator;
import com.coursework1786.eventmanager.databinding.ActivityMainBinding;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private final EventRepository repository = new EventRepository();
    private EventAdapter adapter;

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        adapter = new EventAdapter();
        binding.recyclerEvents.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerEvents.setAdapter(adapter);

        adapter.setOnItemClickListener(event -> showDetailDialog(event));

        binding.fabAdd.setOnClickListener(v -> showAddDialog());

        refreshList();
    }


    private void refreshList() {
        List<Event> events = repository.getAll();
        binding.recyclerEvents.setVisibility(events.isEmpty() ? View.GONE : View.VISIBLE);
        binding.tvEmpty.setVisibility(events.isEmpty() ? View.VISIBLE : View.GONE);
        adapter.setData(events);
    }


    private void showAddDialog() {
        View form = LayoutInflater.from(this).inflate(R.layout.dialog_add_event, null);
        EditText etName = form.findViewById(R.id.etName);
        EditText etDate = form.findViewById(R.id.etDate);
        EditText etLocation = form.findViewById(R.id.etLocation);
        EditText etOrganiser = form.findViewById(R.id.etOrganiser);
        Spinner spinnerType = form.findViewById(R.id.spinnerType);

        ArrayAdapter<EventType> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, EventType.values());
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(adapter);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.form_title)
                .setView(form)
                .setNegativeButton(R.string.form_cancel, (d, w) -> d.dismiss())
                .setPositiveButton(R.string.form_save, (d, w) -> saveEvent(form, d))
                .create();
        dialog.show();
    }


    private void saveEvent(View form, DialogInterface dialog) {
        EditText etName = form.findViewById(R.id.etName);
        EditText etDate = form.findViewById(R.id.etDate);
        EditText etLocation = form.findViewById(R.id.etLocation);
        EditText etOrganiser = form.findViewById(R.id.etOrganiser);
        Spinner spinnerType = form.findViewById(R.id.spinnerType);

        Event event = new Event();
        event.setName(etName.getEditableText().toString().trim());
        event.setDate(etDate.getEditableText().toString().trim());
        event.setLocation(etLocation.getEditableText().toString().trim());
        event.setOrganiser(etOrganiser.getEditableText().toString().trim());
        event.setType((EventType) spinnerType.getSelectedItem());

        String error = EventValidator.validate(event);
        if (!error.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.form_title)
                    .setMessage(getString(R.string.error_validation) + "\n" + error)
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
            return;
        }

        repository.add(event);
        dialog.dismiss();
        refreshList();
    }


    private void showDetailDialog(Event event) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_event_detail, null);
        TextView tvName = view.findViewById(R.id.tvName);
        TextView tvDate = view.findViewById(R.id.tvDate);
        TextView tvLocation = view.findViewById(R.id.tvLocation);
        TextView tvOrganiser = view.findViewById(R.id.tvOrganiser);
        TextView tvType = view.findViewById(R.id.tvType);

        tvName.setText(event.getName());
        tvDate.setText(event.getDate());
        tvLocation.setText(event.getLocation());
        tvOrganiser.setText(event.getOrganiser());
        tvType.setText(event.getType().getLabel());

        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_title)
                .setView(view)
                .setPositiveButton(R.string.dialog_ok, null)
                .show();
    }
}
