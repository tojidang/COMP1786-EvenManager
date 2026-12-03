package com.example.even_manager1;

import android.app.DatePickerDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView tvFormHeader;
    private EditText etEventName;
    private EditText etEventLocation;
    private EditText etOrganiser;

    private Button btnChooseDate;
    private Button btnSaveEvent;
    private Button btnCancelEdit;

    private Spinner spEventType;
    private Spinner spEventStatus;

    private LinearLayout layoutEventList;
    private TextView tvEmpty;

    private String selectedDate = "";

    // SQLite database helper
    private EventDatabaseHelper databaseHelper;

    // ID of the event currently being edited (-1 means adding new event)
    private int editingEventId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Connect database
        databaseHelper = new EventDatabaseHelper(this);

        // Connect XML views
        tvFormHeader = findViewById(R.id.tvFormHeader);
        etEventName = findViewById(R.id.etEventName);
        etEventLocation = findViewById(R.id.etEventLocation);
        etOrganiser = findViewById(R.id.etOrganiser);

        btnChooseDate = findViewById(R.id.btnChooseDate);
        btnSaveEvent = findViewById(R.id.btnSaveEvent);
        btnCancelEdit = findViewById(R.id.btnCancelEdit);

        spEventType = findViewById(R.id.spEventType);
        spEventStatus = findViewById(R.id.spEventStatus);

        layoutEventList = findViewById(R.id.layoutEventList);
        tvEmpty = findViewById(R.id.tvEmpty);

        // Setup dropdown lists
        setupEventTypes();
        setupEventStatuses();

        // Listeners
        btnChooseDate.setOnClickListener(v -> openDatePicker());
        btnSaveEvent.setOnClickListener(v -> saveEvent());
        btnCancelEdit.setOnClickListener(v -> clearForm());

        // Load saved events from SQLite
        displayEvents();
    }

    private void setupEventTypes() {
        String[] types = {
                "Conference",
                "Workshop",
                "Seminar",
                "Social",
                "Other"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                types
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spEventType.setAdapter(adapter);
    }

    private void setupEventStatuses() {
        String[] statuses = {
                "Upcoming",
                "Completed",
                "Cancelled"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                statuses
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spEventStatus.setAdapter(adapter);
    }

    private void openDatePicker() {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    selectedDate = String.format(
                            Locale.getDefault(),
                            "%02d/%02d/%04d",
                            dayOfMonth,
                            month + 1,
                            year
                    );
                    btnChooseDate.setText(selectedDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void saveEvent() {
        String name = etEventName.getText().toString().trim();
        String location = etEventLocation.getText().toString().trim();
        String organiser = etOrganiser.getText().toString().trim();
        String type = spEventType.getSelectedItem() != null ? spEventType.getSelectedItem().toString() : "";
        String status = spEventStatus.getSelectedItem() != null ? spEventStatus.getSelectedItem().toString() : "";

        // Validate event name
        if (name.isEmpty()) {
            etEventName.setError("Please enter event name");
            etEventName.requestFocus();
            return;
        }

        // Validate date & format (dd/MM/yyyy)
        if (selectedDate.isEmpty() || !selectedDate.matches("\\d{2}/\\d{2}/\\d{4}")) {
            Toast.makeText(this, "Please choose a valid event date", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate location
        if (location.isEmpty()) {
            etEventLocation.setError("Please enter location");
            etEventLocation.requestFocus();
            return;
        }

        // Validate organiser
        if (organiser.isEmpty()) {
            etOrganiser.setError("Please enter organiser");
            etOrganiser.requestFocus();
            return;
        }

        long result;
        Event event = new Event(editingEventId, name, selectedDate, location, organiser, type, status);

        if (editingEventId == -1) {
            // INSERT new event
            result = databaseHelper.insertEvent(event);
        } else {
            // UPDATE existing event
            result = databaseHelper.updateEvent(event);
        }

        if (result > 0) {
            if (editingEventId == -1) {
                Toast.makeText(this, "Event added successfully", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Event updated successfully", Toast.LENGTH_SHORT).show();
            }
            clearForm();
            displayEvents();
        } else {
            Toast.makeText(this, "Unable to save event", Toast.LENGTH_SHORT).show();
        }
    }

    private void displayEvents() {
        layoutEventList.removeAllViews();

        List<Event> events = databaseHelper.getAllEventsList();
        tvEmpty.setVisibility(events.isEmpty() ? View.VISIBLE : View.GONE);

        for (Event event : events) {
            createEventCard(event);
        }
    }

    private void createEventCard(Event event) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(24, 24, 24, 24);

        GradientDrawable background = new GradientDrawable();
        background.setColor(Color.WHITE);
        background.setCornerRadius(16);
        background.setStroke(1, Color.rgb(220, 228, 238));
        card.setBackground(background);

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 0, 0, 16);
        card.setLayoutParams(cardParams);

        // Header Row: Title & Status Badge
        LinearLayout headerLayout = new LinearLayout(this);
        headerLayout.setOrientation(LinearLayout.HORIZONTAL);
        headerLayout.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(this);
        title.setText(event.getName());
        title.setTextSize(18);
        title.setTextColor(Color.rgb(23, 54, 93));
        title.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        );
        title.setLayoutParams(titleParams);
        headerLayout.addView(title);

        // Status Badge
        TextView statusBadge = new TextView(this);
        statusBadge.setText(event.getStatus());
        statusBadge.setTextSize(12);
        statusBadge.setTypeface(null, Typeface.BOLD);
        statusBadge.setTextColor(Color.WHITE);
        statusBadge.setPadding(16, 6, 16, 6);

        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setCornerRadius(20);
        int badgeColor;
        if ("Completed".equalsIgnoreCase(event.getStatus()) || "Đã hoàn thành".equalsIgnoreCase(event.getStatus())) {
            badgeColor = Color.parseColor("#2E7D32"); // Green
        } else if ("Cancelled".equalsIgnoreCase(event.getStatus()) || "Đã hủy".equalsIgnoreCase(event.getStatus())) {
            badgeColor = Color.parseColor("#C62828"); // Red
        } else {
            badgeColor = Color.parseColor("#1565C0"); // Blue for Upcoming / Sắp diễn ra
        }
        badgeBg.setColor(badgeColor);
        statusBadge.setBackground(badgeBg);
        headerLayout.addView(statusBadge);

        card.addView(headerLayout);

        // Event details
        addDetail(card, "📅 Date: " + event.getDate());
        addDetail(card, "📍 Location: " + event.getLocation());
        addDetail(card, "👤 Organiser: " + event.getOrganiser());
        addDetail(card, "🏷️ Type: " + event.getType());

        // Button layout (Edit / Delete)
        LinearLayout buttonLayout = new LinearLayout(this);
        buttonLayout.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        buttonParams.setMargins(0, 16, 0, 0);
        buttonLayout.setLayoutParams(buttonParams);

        Button btnEdit = new Button(this);
        btnEdit.setText(R.string.edit_event);
        btnEdit.setAllCaps(false);
        btnEdit.setTextColor(Color.parseColor("#1565C0"));
        btnEdit.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#E3F2FD")));

        Button btnDelete = new Button(this);
        btnDelete.setText("Delete");
        btnDelete.setAllCaps(false);
        btnDelete.setTextColor(Color.parseColor("#C62828"));
        btnDelete.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#FFEBEE")));

        LinearLayout.LayoutParams btnParams1 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        btnParams1.setMarginEnd(8);
        buttonLayout.addView(btnEdit, btnParams1);

        LinearLayout.LayoutParams btnParams2 = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        buttonLayout.addView(btnDelete, btnParams2);

        card.addView(buttonLayout);

        // Listeners
        btnEdit.setOnClickListener(v -> editEvent(event));
        btnDelete.setOnClickListener(v -> confirmDelete(event));

        layoutEventList.addView(card);
    }

    private void addDetail(LinearLayout card, String text) {
        TextView detail = new TextView(this);
        detail.setText(text);
        detail.setTextSize(14);
        detail.setTextColor(Color.DKGRAY);
        detail.setPadding(0, 6, 0, 0);
        card.addView(detail);
    }

    private void editEvent(Event event) {
        editingEventId = event.getId();

        if (tvFormHeader != null) {
            tvFormHeader.setText(R.string.edit_event);
        }

        etEventName.setText(event.getName());
        etEventLocation.setText(event.getLocation());
        etOrganiser.setText(event.getOrganiser());
        selectedDate = event.getDate();
        btnChooseDate.setText(event.getDate());

        setSpinnerSelection(spEventType, event.getType());
        setSpinnerSelection(spEventStatus, event.getStatus());

        btnSaveEvent.setText(R.string.update_event);
        btnCancelEdit.setVisibility(View.VISIBLE);

        etEventName.requestFocus();

        Toast.makeText(this, "Editing: " + event.getName(), Toast.LENGTH_SHORT).show();
    }

    private void setSpinnerSelection(Spinner spinner, String value) {
        if (value == null) return;
        @SuppressWarnings("unchecked")
        ArrayAdapter<String> adapter = (ArrayAdapter<String>) spinner.getAdapter();
        if (adapter != null) {
            int position = adapter.getPosition(value);
            if (position >= 0) {
                spinner.setSelection(position);
            }
        }
    }

    private void confirmDelete(Event event) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Event")
                .setMessage("Are you sure you want to delete \"" + event.getName() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    int result = databaseHelper.deleteEvent(event.getId());
                    if (result > 0) {
                        if (editingEventId == event.getId()) {
                            clearForm();
                        }
                        displayEvents();
                        Toast.makeText(this, "Event deleted successfully", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Unable to delete event", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void clearForm() {
        editingEventId = -1;
        if (tvFormHeader != null) {
            tvFormHeader.setText(R.string.add_new_event);
        }

        etEventName.setText("");
        etEventLocation.setText("");
        etOrganiser.setText("");
        selectedDate = "";
        btnChooseDate.setText(R.string.choose_date);
        spEventType.setSelection(0);
        spEventStatus.setSelection(0);

        btnSaveEvent.setText(R.string.save_event);
        btnCancelEdit.setVisibility(View.GONE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
