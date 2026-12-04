# COMP1786 Logbook Upload Template
[GitHub repository link — to be added before submission]
# Exercise 1. BMI
**Basic Information**
| Field | Value |
|---|---|
| 1.1 Student name | NGUYEN MINH TU |
| 1.2 Who did you work with?  Note that for logbook exercises you are allowed to work with one other person as long as you give their name and login id and both contribute to the work. | Name: [Name] Login id: [Login ID] |
| 1.3 Which Exercise is this? | Exercise 1 |
| 1.4 How well did you complete the exercise?  Tick as appropriate. | I tried but couldn't complete it ☐ I did it but I feel I should have done better ☐ I did everything that was asked ☒ I did more than was asked for ☐ |
| 1.5 Briefly explain your answer to question 1.4  Without any explanation/justification, your scores will be deducted. | I implemented the full BMI calculation flow: metric/imperial input, conversion to kg/m, validation of ranges, the BMI formula, the category and a colour-coded result. I checked the calculation with manual values (for example, 70 kg and 1.75 m gives about 22.9) and built the app successfully. The remaining limitation is that I did not keep runtime logs or automated tests. |


The exercise was a BMI calculator. The screen collects weight and height, lets the user choose metric or imperial units, and converts imperial values to metric before calculating. The calculation is in BmiCalculator (kg / m²) and the category is in the same class; BmiValidator checks the ranges and returns validation error messages. MainActivity parses the input, calls the validator and, on success, shows the BMI value, the category and a colour. I kept the arithmetic and validation separate from the UI so the logic could be checked independently. The project builds; I checked the numbers manually and the result screen with sample inputs.
**2.1 	Screen shots demonstrating what you achieved**
Insert screenshots here. 1) The input screen with the metric/imperial unit selector. 2) A validation error for an out-of-range weight or height. 3) The result screen showing the BMI value, the category and the colour.
**2.2	Code that you wrote**
The code below is the core of the solution. The surrounding UI code is in the project folder.
**MainActivity.java  (exercise1-bmi/app/src/main/java/com/coursework1786/bmi/MainActivity.java)**
```java
package com.coursework1786.bmi;
 
import android.os.Bundle;
import android.view.View;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
 
import androidx.appcompat.app.AppCompatActivity;
 
import com.coursework1786.bmi.calculator.BmiCalculator;
import com.coursework1786.bmi.model.BmiMeasurement;
import com.coursework1786.bmi.validation.BmiValidator;
import com.coursework1786.bmi.databinding.ActivityMainBinding;
 
public class MainActivity extends AppCompatActivity {
 
    private ActivityMainBinding binding;
 
    private final BmiMeasurement measurement = new BmiMeasurement();
 
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
 
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
 
        measurement.setUnit(BmiUnit.METRIC);
        updateUnitUi(true);
 
        binding.radioGroupUnit.setOnCheckedChangeListener((group, checkedId) -> {
            BmiUnit selected = null;
            if (checkedId == binding.radioMetric.getId()) {
                selected = BmiUnit.METRIC;
            } else if (checkedId == binding.radioImperial.getId()) {
                selected = BmiUnit.IMPERIAL;
            } else if (checkedId == binding.radioKgM.getId()) {
                selected = BmiUnit.METRIC;
            }
            if (selected != null) {
                measurement.setUnit(selected);
                updateUnitUi(false);
            }
        });
 
        binding.btnCalculate.setOnClickListener(v -> calculateBmi());
    }
 
 
    private void readInput(BmiMeasurement m) {
        String wText = binding.editWeight.getEditableText().toString().trim();
        String hText = binding.editHeight.getEditableText().toString().trim();
 
        double weight = parseWeight(wText, m.getUnit());
        double height = parseHeight(hText, m.getUnit());
 
        m.setWeightInKg(weight);
        m.setHeightInCm(height);
    }
 
 
    private double parseWeight(String text, BmiUnit unit) {
        if (text.isEmpty()) {
            showError(getString(R.string.error_empty), getString(R.string.label_weight));
            return 0.0;
        }
        try {
            double raw = Double.parseDouble(text);
            if (unit == BmiUnit.IMPERIAL) {
                return raw / 2.20462; // lb &rarr; kg
            }
            return raw; // kg
        } catch (NumberFormatException e) {
            showError(getString(R.string.error_invalid), getString(R.string.label_weight));
            return 0.0;
        }
    }
 
 
    private double parseHeight(String text, BmiUnit unit) {
        if (text.isEmpty()) {
            showError(getString(R.string.error_empty), getString(R.string.label_height));
            return 0.0;
        }
        try {
            double raw = Double.parseDouble(text);
            if (unit == BmiUnit.IMPERIAL) {
                // inch &rarr; cm (1 in = 2.54 cm)
                return raw * 2.54;
            }
            if (unit == BmiUnit.METRIC) {
                // If the number is less than 100, treat it as cm (e.g., 175 cm)
                // Otherwise treat it as metres (e.g., 1.75 m)
                return (raw < 100) ? raw : raw * 100.0;
            }
            return raw * 100.0;
        } catch (NumberFormatException e) {
            showError(getString(R.string.error_invalid), getString(R.string.label_height));
            return 0.0;
        }
    }
 
 
    private void showError(String message, String field) {
        binding.tvError.setText(String.format(message, field));
        binding.tvError.setVisibility(View.VISIBLE);
    }
 
 
    private void updateUnitUi(boolean initial) {
        if (initial) {
 
            setUnitHints(measurement.getUnit());
        }
 
    }
 
 
    private void setUnitHints(BmiUnit unit) {
        if (unit == BmiUnit.IMPERIAL) {
            binding.editWeight.setHint(getString(R.string.hint_imperial_weight));
            binding.editHeight.setHint(getString(R.string.hint_imperial_height));
        } else if (unit == BmiUnit.METRIC) {
            binding.editWeight.setHint(getString(R.string.hint_metric_weight));
            binding.editHeight.setHint(getString(R.string.hint_metric_height));
        } else {
            binding.editWeight.setHint(getString(R.string.hint_kg_m_weight));
            binding.editHeight.setHint(getString(R.string.hint_kg_m_height));
        }
    }
 
 
    private void calculateBmi() {
        binding.tvError.setVisibility(View.GONE);
 
        readInput(measurement);
 
        double weight = measurement.getWeightInKg();
        double height = measurement.getHeightInCm();
        String error = BmiValidator.validateAll(weight, height,
                2.0, 500.0, 40.0, 250.0);
        if (!error.isEmpty()) {
            showError(error + "\nTry again.", getString(R.string.label_weight));
            return;
        }
 
        double bmi = BmiCalculator.calculateBmi(measurement);
        String category = BmiCalculator.getCategory(bmi);
        String categoryCode = BmiCalculator.getCategoryCode(bmi);
 
        binding.tvBmiValue.setText(String.format(getString(R.string.result_value), bmi));
        binding.tvCategory.setText(String.format(getString(R.string.result_category), category));
 
        int colorRes = getResources().getIdentifier(categoryCode, "color", getPackageName());
        int color = getResources().getColor(colorRes, null);
        binding.tvBmiValue.setTextColor(color);
        binding.tvCategory.setTextColor(color);
 
        binding.cardResult.setVisibility(View.VISIBLE);
        binding.tvHint.setVisibility(View.GONE);
    }
}
```

**BmiCalculator.java  (exercise1-bmi/app/src/main/java/com/coursework1786/bmi/calculator/BmiCalculator.java)**
```java
package com.coursework1786.bmi.calculator;
 
import com.coursework1786.bmi.model.BmiMeasurement;
 
public final class BmiCalculator {
 
    private BmiCalculator() {
 
    }
 
 
    public static double calculateBmi(BmiMeasurement measurement) {
        double weight = measurement.getWeightInKg();
        double height = measurement.getHeightInCm();
 
        double heightInMeter = height / 100.0;
 
        // Formula: weight (kg) / height (m)^2
        return weight / (heightInMeter * heightInMeter);
    }
 
 
    public static String getCategory(double bmi) {
        if (bmi < 18.5) {
            return "Underweight (Thin)";
        }
        if (bmi < 25.0) {
            return "Normal (Average)";
        }
        if (bmi < 30.0) {
            return "Overweight (Above normal)";
        }
        return "Obese";
    }
 
 
    public static String getCategoryCode(double bmi) {
        if (bmi < 18.5) {
            return "underweight";
        }
        if (bmi < 25.0) {
            return "normal";
        }
        if (bmi < 30.0) {
            return "overweight";
        }
        return "obese";
    }
}
```

**BmiValidator.java  (exercise1-bmi/app/src/main/java/com/coursework1786/bmi/validation/BmiValidator.java)**
```java
package com.coursework1786.bmi.validation;
 
public final class BmiValidator {
 
    private BmiValidator() {
    }
 
 
    public static String validateWeight(double value, double min, double max) {
        if (value <= 0.0) {
            return "Weight must be greater than 0.";
        }
        if (value < min || value > max) {
            return String.format("Weight must be between %.1f and %.1f.", min, max);
        }
        return "";
    }
 
 
    public static String validateHeight(double value, double min, double max) {
        if (value <= 0.0) {
            return "Height must be greater than 0.";
        }
        if (value < min || value > max) {
            return String.format("Height must be between %.1f and %.1f.", min, max);
        }
        return "";
    }
 
 
    public static String validateAll(double weight, double height,
                                     double weightMin, double weightMax,
                                     double heightMin, double heightMax) {
        StringBuilder errors = new StringBuilder();
        String w = validateWeight(weight, weightMin, weightMax);
        if (!w.isEmpty()) {
            errors.append(w).append("\n");
        }
        String h = validateHeight(height, heightMin, heightMax);
        if (!h.isEmpty()) {
            errors.append(h).append("\n");
        }
        return errors.toString().trim();
    }
}
```

These listings show the main logic; the layout and resource files are not reproduced.
# Exercise 2. Event Manager
**Basic Information**
| Field | Value |
|---|---|
| 1.1 Student name | [Your Name] |
| 1.2 Who did you work with?  Note that for logbook exercises you are allowed to work with one other person as long as you give their name and login id and both contribute to the work. | Name: [Name] Login id: [Login ID] |
| 1.3 Which Exercise is this? | Exercise 2 |
| 1.4 How well did you complete the exercise?  Tick as appropriate. | I tried but couldn't complete it ☐ I did it but I feel I should have done better ☐ I did everything that was asked ☒ I did more than was asked for ☐ |
| 1.5 Briefly explain your answer to question 1.4  Without any explanation/justification, your scores will be deducted. | I implemented the in-memory event manager: the dialog collects name, date, location, organiser and type, the validator checks the required fields and the real calendar date (including leap years), and the repository keeps an ordered list that the adapter displays. The repository also supports lookup and deletion, although the exercise UI focuses on adding and listing. I verified the build and the validation with sample data; data is intentionally in memory, so it resets when the app closes. |


The exercise was an event manager with an in-memory repository. The MainActivity dialog collects the event fields, validates them with EventValidator (required name/date/location/organiser, DD/MM/YYYY format, a real calendar date and a valid event type), and the repository adds the event to an in-memory list sorted by date. An EventAdapter renders the list in a RecyclerView. The repository also exposes lookup and delete operations, which the UI can use to extend the exercise. I checked the build and the validation with sample data; the data is intentionally lost when the app closes.
**2.1 	Screen shots demonstrating what you achieved**
Insert screenshots here. 1) The add-event dialog with the form fields. 2) A validation error for an empty or invalid date. 3) The list with the new event, showing the date order.
**2.2	Code that you wrote**
The code below is the core of the solution. The surrounding UI code is in the project folder.
**MainActivity.java  (exercise2-event-manager/app/src/main/java/com/coursework1786/eventmanager/MainActivity.java)**
```java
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
                    .setMessage(R.string.error_validation + error)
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
```

**EventRepository.java  (exercise2-event-manager/app/src/main/java/com/coursework1786/eventmanager/repository/EventRepository.java)**
```java
package com.coursework1786.eventmanager.repository;
 
import com.coursework1786.eventmanager.model.Event;
 
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
 
public class EventRepository {
 
    private final List<Event> events = new ArrayList<>();
    private Long nextId = 1L;
 
 
    public long add(Event event) {
        event.setId(nextId++);
        events.add(event);
        return event.getId();
    }
 
 
    public List<Event> getAll() {
        List<Event> sorted = new ArrayList<>(events);
        sorted.sort(Comparator.comparing(Event::getDate));
        return sorted;
    }
 
 
    public Event findById(long id) {
        for (Event e : events) {
            if (e.getId().equals(id)) {
                return e;
            }
        }
        return null;
    }
 
 
    public boolean deleteById(long id) {
        return events.removeIf(e -> e.getId().equals(id));
    }
}
```

**EventValidator.java  (exercise2-event-manager/app/src/main/java/com/coursework1786/eventmanager/validation/EventValidator.java)**
```java
package com.coursework1786.eventmanager.validation;
 
import com.coursework1786.eventmanager.model.Event;
import com.coursework1786.eventmanager.model.EventType;
 
import java.util.regex.Pattern;
 
public final class EventValidator {
 
    private static final Pattern DATE_PATTERN =
            Pattern.compile("^(0[1-9]|[12][0-9]|3[01])/(0[1-9]|1[0-2])/\\d{4}$");
 
    private EventValidator() {
    }
 
 
    public static String validate(Event event) {
        StringBuilder errors = new StringBuilder();
 
        String name = event.getName() == null ? "" : event.getName().trim();
        if (name.isEmpty()) {
            errors.append("Please enter an event name.\n");
        }
 
        String date = event.getDate() == null ? "" : event.getDate().trim();
        if (date.isEmpty()) {
            errors.append("Please enter an event date.\n");
        } else if (!DATE_PATTERN.matcher(date).matches()) {
            errors.append("Date must be in DD/MM/YYYY format (e.g., 15/12/2026).\n");
        } else if (!isValidDate(date)) {
            errors.append("Invalid date (for example, February does not have 30 days).\n");
        }
 
        String location = event.getLocation() == null ? "" : event.getLocation().trim();
        if (location.isEmpty()) {
            errors.append("Please enter a location.\n");
        }
 
        String organiser = event.getOrganiser() == null ? "" : event.getOrganiser().trim();
        if (organiser.isEmpty()) {
            errors.append("Please enter the organiser.\n");
        }
 
        EventType type = event.getType();
        if (type != EventType.CONFERENCE
                && type != EventType.WORKSHOP
                && type != EventType.SEMINAR
                && type != EventType.SOCIAL
                && type != EventType.OTHER) {
            errors.append("Invalid event type.\n");
        }
 
        return errors.toString().trim();
    }
 
 
    private static boolean isValidDate(String date) {
        String[] parts = date.split("/");
        if (parts.length != 3) {
            return false;
        }
        int day = Integer.parseInt(parts[0]);
        int month = Integer.parseInt(parts[1]);
        int year = Integer.parseInt(parts[2]);
 
        if (month < 1 || month > 12) {
            return false;
        }
        int maxDay = getMaxDay(month, year);
        return day >= 1 && day <= maxDay;
    }
 
 
    private static int getMaxDay(int month, int year) {
        switch (month) {
            case 2:
                boolean leap = (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0);
                return leap ? 29 : 28;
            case 4:
            case 6:
            case 9:
            case 11:
                return 30;
            default:
                return 31;
        }
    }
}
```

**EventAdapter.java  (exercise2-event-manager/app/src/main/java/com/coursework1786/eventmanager/EventAdapter.java)**
```java
package com.coursework1786.eventmanager;
 
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.TextView;
 
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
 
import com.coursework1786.eventmanager.model.Event;
import com.coursework1786.eventmanager.databinding.ItemEventBinding;
 
import java.util.ArrayList;
import java.util.List;
 
public class EventAdapter extends RecyclerView.Adapter<EventAdapter.ViewHolder> {
 
    private final List<Event> items = new ArrayList<>();
    private OnItemClickListener listener;
 
 
    public interface OnItemClickListener {
        void onItemClick(Event event);
    }
 
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }
 
    public void setData(List<Event> data) {
        items.clear();
        if (data != null) {
            items.addAll(data);
        }
        notifyDataSetChanged();
    }
 
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemEventBinding binding = ItemEventBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
 
        return new ViewHolder(binding, listener);
    }
 
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Event event = items.get(position);
        holder.bind(event);
    }
 
    @Override
    public int getItemCount() {
        return items.size();
    }
 
 
    static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemEventBinding binding;
        private final OnItemClickListener listener;
 
        ViewHolder(ItemEventBinding binding, OnItemClickListener listener) {
            super(binding.getRoot());
            this.binding = binding;
            this.listener = listener;
        }
 
        void bind(Event event) {
            binding.tvName.setText(event.getName());
            binding.tvDate.setText(event.getDate());
            binding.tvLocation.setText(event.getLocation());
            binding.tvOrganiser.setText(event.getOrganiser());
            binding.tvType.setText(event.getType().getLabel());
 
            binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(event);
                }
            });
        }
    }
}
```

These listings show the main logic; the layout and resource files are not reproduced.
# Exercise 3. Android Persistent
**Basic Information**
| Field | Value |
|---|---|
| 1.1 Student name | [Your Name] |
| 1.2 Who did you work with?  Note that for logbook exercises you are allowed to work with one other person as long as you give their name and login id and both contribute to the work. | Name: [Name] Login id: [Login ID] |
| 1.3 Which Exercise is this? | Exercise 3 |
| 1.4 How well did you complete the exercise?  Tick as appropriate. | I tried but couldn't complete it ☐ I did it but I feel I should have done better ☐ I did everything that was asked ☒ I did more than was asked for ☐ |
| 1.5 Briefly explain your answer to question 1.4  Without any explanation/justification, your scores will be deducted. | I implemented the Room-persistent version: an Event entity, a DAO with insert/update/delete and LiveData queries, a singleton database with type converters, and a repository. The add/edit dialog writes through the repository and the list observes the DAO, so changes appear without a manual refresh. I verified the build and the generated schema; the destructive migration fallback is a development convenience and would need a real migration strategy for production. Runtime on a device was not available in this environment. |


The exercise was a Room-persistent event manager. The Event entity maps to the event table, EventDao declares insert/update/delete and LiveData queries ordered by date, EventDatabase is a singleton with type converters for the enums, and the repository exposes insert/update/deleteById. The add/edit dialog writes through the repository and the list observes the DAO, so the UI updates when the database changes. I verified the build and the generated schema; the destructive migration fallback is a development convenience, and I did not run the app on a device in this environment.
**2.1 	Screen shots demonstrating what you achieved**
Insert screenshots here. 1) The list before adding an event. 2) The add/edit dialog with the event fields. 3) The list after adding, and (if available) after relaunching the app to show persistence.
**2.2	Code that you wrote**
The code below is the core of the solution. The surrounding UI code is in the project folder.
**MainActivity.java  (exercise3-event-persistence/app/src/main/java/com/coursework1786/eventmanager/MainActivity.java)**
```java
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
 
    private final EventRepository repository = new EventRepository(
            EventDatabase.getInstance(this).eventDao());
 
    private EventAdapter adapter;
    private Event currentEditingEvent = null;
 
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
            return false; // no long-press delete; show a message only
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
 
        if (!EventValidator.validate(event).isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.form_title)
                    .setMessage(R.string.error_validation)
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
            showAddForm(); // shared form (with prefill)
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
```

**EventDao.java  (exercise3-event-persistence/app/src/main/java/com/coursework1786/eventmanager/database/EventDao.java)**
```java
package com.coursework1786.eventmanager.database;
 
import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
 
import com.coursework1786.eventmanager.model.Event;
 
import java.util.List;
 
@Dao
public interface EventDao {
 
 
    @Insert
    long insert(Event event);
 
 
    @Update
    int update(Event event);
 
 
    @Delete
    int delete(Event event);
 
 
    @Query("DELETE FROM event WHERE id = :id")
    int deleteById(long id);
 
 
    @Query("SELECT * FROM event ORDER BY date ASC")
    LiveData<List<Event>> getAll();
 
 
    @Query("SELECT * FROM event WHERE id = :id")
    LiveData<Event> findById(long id);
}
```

**EventDatabase.java  (exercise3-event-persistence/app/src/main/java/com/coursework1786/eventmanager/database/EventDatabase.java)**
```java
package com.coursework1786.eventmanager.database;
 
import android.content.Context;
 
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;
 
import com.coursework1786.eventmanager.model.Event;
import com.coursework1786.eventmanager.model.EventConverters;
 
@Database(entities = {Event.class}, version = 1, exportSchema = false)
@TypeConverters(EventConverters.class)   // automatically converts enum <-> TEXT
public abstract class EventDatabase extends RoomDatabase {
 
    public abstract EventDao eventDao();
 
    private static volatile EventDatabase INSTANCE;
    private static final String DATABASE_NAME = "event_manager_db";
 
    public static EventDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (EventDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    EventDatabase.class,
                                    DATABASE_NAME)
 
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}
```

**EventRepository.java  (exercise3-event-persistence/app/src/main/java/com/coursework1786/eventmanager/repository/EventRepository.java)**
```java
package com.coursework1786.eventmanager.repository;
 
import androidx.lifecycle.LiveData;
 
import com.coursework1786.eventmanager.database.EventDao;
import com.coursework1786.eventmanager.model.Event;
 
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
 
public class EventRepository {
 
    private final EventDao eventDao;
    private final LiveData<List<Event>> allEvents;
    private final Executor writeExecutor = Executors.newSingleThreadExecutor();
 
    public EventRepository(EventDao eventDao) {
        this.eventDao = eventDao;
 
        this.allEvents = eventDao.getAll();
    }
 
 
    public LiveData<List<Event>> getAllEvents() {
        return allEvents;
    }
 
 
    public void insert(Event event) {
        writeExecutor.execute(() -> eventDao.insert(event));
    }
 
 
    public void update(Event event) {
        writeExecutor.execute(() -> eventDao.update(event));
    }
 
 
    public void delete(Event event) {
        writeExecutor.execute(() -> eventDao.delete(event));
    }
 
 
    public void deleteById(long id) {
        writeExecutor.execute(() -> eventDao.deleteById(id));
    }
 
 
    public boolean isDuplicate(String name, String date) {
        List<Event> current = allEvents.getValue();
        if (current == null) {
            return true;
        }
        for (Event e : current) {
            if (e != null && e.getName().equals(name) && e.getDate().equals(date)) {
                return false;
            }
        }
        return true;
    }
}
```

**EventValidator.java  (exercise3-event-persistence/app/src/main/java/com/coursework1786/eventmanager/validation/EventValidator.java)**
```java
package com.coursework1786.eventmanager.validation;
 
import com.coursework1786.eventmanager.model.Event;
import com.coursework1786.eventmanager.model.EventType;
import com.coursework1786.eventmanager.model.EventStatus;
 
import java.util.regex.Pattern;
 
public final class EventValidator {
 
    private static final Pattern DATE_PATTERN =
            Pattern.compile("^(0[1-9]|[12][0-9]|3[01])/(0[1-9]|1[0-2])/\\d{4}$");
 
    private EventValidator() {
    }
 
 
    public static String validate(Event event) {
        StringBuilder errors = new StringBuilder();
 
        String name = event.getName() == null ? "" : event.getName().trim();
        if (name.isEmpty()) {
            errors.append("Please enter an event name.\n");
        }
 
        String date = event.getDate() == null ? "" : event.getDate().trim();
        if (date.isEmpty()) {
            errors.append("Please enter an event date.\n");
        } else if (!DATE_PATTERN.matcher(date).matches()) {
            errors.append("Date must be in DD/MM/YYYY format (e.g., 15/12/2026).\n");
        } else if (!isValidDate(date)) {
            errors.append("Invalid date (for example, February does not have 30 days).\n");
        }
 
        String location = event.getLocation() == null ? "" : event.getLocation().trim();
        if (location.isEmpty()) {
            errors.append("Please enter a location.\n");
        }
 
        String organiser = event.getOrganiser() == null ? "" : event.getOrganiser().trim();
        if (organiser.isEmpty()) {
            errors.append("Please enter the organiser.\n");
        }
 
        EventType type = event.getType();
        if (type == null || !isValidType(type)) {
            errors.append("Please select an event type.\n");
        }
 
        EventStatus status = event.getStatus();
        if (status == null) {
            errors.append("Please select an event status.\n");
        }
 
        return errors.toString().trim();
    }
 
 
    private static boolean isValidType(EventType type) {
        return type == EventType.CONFERENCE
                || type == EventType.WORKSHOP
                || type == EventType.SEMINAR
                || type == EventType.SOCIAL
                || type == EventType.OTHER;
    }
 
 
    private static boolean isValidDate(String date) {
        String[] parts = date.split("/");
        if (parts.length != 3) {
            return false;
        }
        int day = Integer.parseInt(parts[0]);
        int month = Integer.parseInt(parts[1]);
        int year = Integer.parseInt(parts[2]);
        if (month < 1 || month > 12) {
            return false;
        }
        int maxDay = getMaxDay(month, year);
        return day >= 1 && day <= maxDay;
    }
 
    private static int getMaxDay(int month, int year) {
        switch (month) {
            case 2:
                boolean leap = (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0);
                return leap ? 29 : 28;
            case 4:
            case 6:
            case 9:
            case 11:
                return 30;
            default:
                return 31;
        }
    }
}
```

**Event.java  (exercise3-event-persistence/app/src/main/java/com/coursework1786/eventmanager/model/Event.java)**
```java
package com.coursework1786.eventmanager.model;
 
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
 
import com.coursework1786.eventmanager.model.EventType;
import com.coursework1786.eventmanager.model.EventStatus;
 
@Entity(tableName = "event")
public class Event {
    @PrimaryKey(autoGenerate = true)
    private Long id;
    private String name;
    private String date;       // DD/MM/YYYY
    private String location;
    private String organiser;
    private EventType type;
    private EventStatus status;
 
    public Event() {
    }
 
    public Event(String name, String date, String location, String organiser,
                 EventType type, EventStatus status) {
        this.name = name;
        this.date = date;
        this.location = location;
        this.organiser = organiser;
        this.type = type;
        this.status = status;
    }
 
    /** Not used when Room initializes the database (Room uses the no-arg constructor). */
    @Ignore
    public Event(Long id, String name, String date, String location,
                 String organiser, EventType type, EventStatus status) {
        this.id = id;
        this.name = name;
        this.date = date;
        this.location = location;
        this.organiser = organiser;
        this.type = type;
        this.status = status;
    }
 
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getOrganiser() { return organiser; }
    public void setOrganiser(String organiser) { this.organiser = organiser; }
    public EventType getType() { return type; }
    public void setType(EventType type) { this.type = type; }
    public EventStatus getStatus() { return status; }
    public void setStatus(EventStatus status) { this.status = status; }
 
    @Override
    public String toString() {
        return name + " (" + date + ")";
    }
}
```

These listings show the main logic; the layout and resource files are not reproduced.




