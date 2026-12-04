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
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.coursework1786.eventmanager.database.EventDatabase;
import com.coursework1786.eventmanager.database.EventDao;
import com.coursework1786.eventmanager.model.Event;
import com.coursework1786.eventmanager.model.EventType;
import com.coursework1786.eventmanager.model.EventStatus;
import com.coursework1786.eventmanager.repository.EventRepository;
import com.coursework1786.eventmanager.databinding.ActivityMainBinding;
import com.coursework1786.eventmanager.databinding.DialogEventDetailBinding;
import com.coursework1786.eventmanager.validation.EventValidator;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private EventRepository repository;

    private EventAdapter adapter;
    private Event currentEditingEvent = null;

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        repository = new EventRepository(EventDatabase.getInstance(this).eventDao());

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        adapter = new EventAdapter();
        binding.recyclerEvents.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerEvents.setAdapter(adapter);

        adapter.setOnItemClickListener(event -> showDetailDialog(event));

        binding.fabAdd.setOnClickListener(v -> {
            if (currentEditingEvent != null) {
                showEditForm(currentEditingEvent);
            } else {
                showAddForm();
            }
        });

        loadList();

        binding.fabAdd.setOnLongClickListener(v -> {
            Toast.makeText(this, "Hold to set edit mode",
                    Toast.LENGTH_SHORT).show();
            return false; 
        });
    }


    private void loadList() {
        repository.getAllEvents().observe(this, events -> {
            binding.recyclerEvents.setVisibility(events.isEmpty() ? View.GONE : View.VISIBLE);
            binding.tvEmpty.setVisibility(events.isEmpty() ? View.VISIBLE : View.GONE);
            adapter.setData(events);
        });
    }


    private void showAddForm() {
        View form = LayoutInflater.from(this).inflate(
                R.layout.dialog_event_form, null);
        EditText etName = form.findViewById(R.id.etName);
        EditText etDate = form.findViewById(R.id.etDate);
        EditText etLocation = form.findViewById(R.id.etLocation);
        EditText etOrganiser = form.findViewById(R.id.etOrganiser);
        Spinner spinnerType = form.findViewById(R.id.spinnerType);
        Spinner spinnerStatus = form.findViewById(R.id.spinnerStatus);

        ArrayAdapter<EventType> typeAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, EventType.values());
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(typeAdapter);

        ArrayAdapter<EventStatus> statusAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, EventStatus.values());
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(statusAdapter);

        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.form_title)
                .setView(form)
                .create();
        dialog.setButton(getResources().getString(R.string.form_cancel), (d, w) -> dialog.dismiss());
        dialog.setButton(getResources().getString(R.string.form_save), (dk, w) -> saveNew(form, dialog));
        dialog.show();
    }


    private void saveNew(View form, DialogInterface dialog) {
        EditText etName = form.findViewById(R.id.etName);
        EditText etDate = form.findViewById(R.id.etDate);
        EditText etLocation = form.findViewById(R.id.etLocation);
        EditText etOrganiser = form.findViewById(R.id.etOrganiser);
        Spinner spinnerType = form.findViewById(R.id.spinnerType);
        Spinner spinnerStatus = form.findViewById(R.id.spinnerStatus);

        String name = etName.getEditableText().toString().trim();
        String date = etDate.getEditableText().toString().trim();
        String location = etLocation.getEditableText().toString().trim();
        String organiser = etOrganiser.getEditableText().toString().trim();

        EventType type = (EventType) spinnerType.getSelectedItem();
        EventStatus status = (EventStatus) spinnerStatus.getSelectedItem();

        Event event = new Event(name, date, location, organiser, type, status);

        String error = EventValidator.validate(event);
        if (!error.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.form_title)
                    .setMessage(getString(R.string.error_validation) + "\n" + error)
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
            return;
        }

        if (!repository.isDuplicate(name, date)) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.form_title)
                    .setMessage("An event with this name and date already exists. Please edit it.")
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
            return;
        }

        repository.insert(event);
        dialog.dismiss();
        loadList();
    }


    private void showEditForm(Event event) {
        currentEditingEvent = event;

        View form = LayoutInflater.from(this).inflate(
                R.layout.dialog_event_form, null);
        EditText etName = form.findViewById(R.id.etName);
        EditText etDate = form.findViewById(R.id.etDate);
        EditText etLocation = form.findViewById(R.id.etLocation);
        EditText etOrganiser = form.findViewById(R.id.etOrganiser);
        Spinner spinnerType = form.findViewById(R.id.spinnerType);
        Spinner spinnerStatus = form.findViewById(R.id.spinnerStatus);

        etName.setText(event.getName());
        etDate.setText(event.getDate());
        etLocation.setText(event.getLocation());
        etOrganiser.setText(event.getOrganiser());

        ArrayAdapter<EventType> typeAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, EventType.values());
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(typeAdapter);
        spinnerType.setSelection(typeAdapter.getPosition(
                event.getType()));

        ArrayAdapter<EventStatus> statusAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, EventStatus.values());
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(statusAdapter);
        spinnerStatus.setSelection(statusAdapter.getPosition(
                event.getStatus()));

        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.form_edit_title)
                .setView(form)
                .create();
        dialog.setButton(getResources().getString(R.string.form_cancel), (d, w) -> dialog.dismiss());
        dialog.setButton(getResources().getString(R.string.form_save), (dk, w) -> saveEdit(form, dialog, event));
        dialog.show();
    }


    private void saveEdit(View form, DialogInterface dialog, Event event) {
        EditText etName = form.findViewById(R.id.etName);
        EditText etDate = form.findViewById(R.id.etDate);
        EditText etLocation = form.findViewById(R.id.etLocation);
        EditText etOrganiser = form.findViewById(R.id.etOrganiser);
        Spinner spinnerType = form.findViewById(R.id.spinnerType);
        Spinner spinnerStatus = form.findViewById(R.id.spinnerStatus);

        event.setName(etName.getEditableText().toString().trim());
        event.setDate(etDate.getEditableText().toString().trim());
        event.setLocation(etLocation.getEditableText().toString().trim());
        event.setOrganiser(etOrganiser.getEditableText().toString().trim());
        event.setType((EventType) spinnerType.getSelectedItem());
        event.setStatus((EventStatus) spinnerStatus.getSelectedItem());

        repository.update(event);
        currentEditingEvent = null;
        dialog.dismiss();
        loadList();
    }


    private void showDetailDialog(Event event) {
        View view = LayoutInflater.from(this).inflate(
                R.layout.dialog_event_detail, null);
        TextView tvName = view.findViewById(R.id.tvName);
        TextView tvDate = view.findViewById(R.id.tvDate);
        TextView tvLocation = view.findViewById(R.id.tvLocation);
        TextView tvOrganiser = view.findViewById(R.id.tvOrganiser);
        TextView tvType = view.findViewById(R.id.tvType);
        TextView tvStatus = view.findViewById(R.id.tvStatus);

        tvName.setText(event.getName());
        tvDate.setText(event.getDate());
        tvLocation.setText(event.getLocation());
        tvOrganiser.setText(event.getOrganiser());
        tvType.setText(event.getType().getLabel());
        tvStatus.setText(event.getStatus().getLabel());

        view.findViewById(R.id.btnEdit).setOnClickListener(v -> {
            currentEditingEvent = event;
            showAddForm(); 
        });

        view.findViewById(R.id.btnDelete).setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.dialog_title)
                    .setMessage("Delete event \"" + event.getName() + "\"?")
                    .setNegativeButton(R.string.dialog_ok, (d, w) -> {
                        repository.deleteById(event.getId());
                        loadList();
                    })
                    .setPositiveButton(R.string.dialog_ok, null)
                    .show();
        });

        new AlertDialog.Builder(this)
                .setTitle(R.string.dialog_title)
                .setView(view)
                .setNegativeButton(R.string.dialog_ok, null)
                .show();
    }
}
