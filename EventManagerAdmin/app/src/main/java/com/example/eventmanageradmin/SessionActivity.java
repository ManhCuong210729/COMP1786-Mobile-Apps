package com.example.eventmanageradmin;

import android.app.DatePickerDialog;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import com.google.zxing.BarcodeFormat;
import com.journeyapps.barcodescanner.BarcodeEncoder;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;

public class SessionActivity extends AppCompatActivity {

    private int eventId;
    private String eventName;
    private String eventDate;
    private DatabaseHelper dbHelper;

    // Event Edit Views
    private EditText edtEditEventName, edtEditEventDate, edtEditEventLocation;
    private Spinner spinnerEditEventType;
    private RadioGroup rgEditEventStatus;
    private Button btnUpdateEventInfo;

    // Session Add / Edit Views
    private TextView tvEventTitle, tvFormHeader;
    private EditText edtSessionName, edtSessionTime, edtSpeaker, edtRoom, edtSessionDescription;
    private Spinner spinnerType;
    private Button btnAddSession, btnCancelEdit;
    private ListView listViewSessions;
    private SearchView searchViewSession;

    private ArrayAdapter<String> eventTypeAdapter;
    private ArrayAdapter<String> typeAdapter;
    private ArrayList<HashMap<String, String>> sessionList;
    private int editingSessionId = -1;

    private final String[] eventTypes = {"Conference", "Workshop", "Seminar", "Networking", "Exhibition"};
    private final String[] sessionTypes = {"Workshop", "Presentation", "Panel Discussion", "Networking", "Keynote", "Others"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_session);

        dbHelper = new DatabaseHelper(this);

        eventId = getIntent().getIntExtra("EVENT_ID", -1);
        eventName = getIntent().getStringExtra("EVENT_NAME");

        // Bind Event Edit Views
        edtEditEventName = findViewById(R.id.edtEditEventName);
        edtEditEventDate = findViewById(R.id.edtEditEventDate);
        edtEditEventLocation = findViewById(R.id.edtEditEventLocation);
        spinnerEditEventType = findViewById(R.id.spinnerEditEventType);
        rgEditEventStatus = findViewById(R.id.rgEditEventStatus);
        btnUpdateEventInfo = findViewById(R.id.btnUpdateEventInfo);

        // Bind Session Views
        tvEventTitle = findViewById(R.id.tvEventTitle);
        tvFormHeader = findViewById(R.id.tvFormHeader);
        edtSessionName = findViewById(R.id.edtSessionName);
        edtSessionTime = findViewById(R.id.edtSessionTime);
        edtSpeaker = findViewById(R.id.edtSpeaker);
        edtRoom = findViewById(R.id.edtRoom);
        edtSessionDescription = findViewById(R.id.edtSessionDescription);
        spinnerType = findViewById(R.id.spinnerType);
        btnAddSession = findViewById(R.id.btnAddSession);
        btnCancelEdit = findViewById(R.id.btnCancelEdit);
        listViewSessions = findViewById(R.id.listViewSessions);
        searchViewSession = findViewById(R.id.searchViewSession);

        eventTypeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, eventTypes);
        spinnerEditEventType.setAdapter(eventTypeAdapter);

        typeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, sessionTypes);
        spinnerType.setAdapter(typeAdapter);

        loadEventInfo();
        resetFormToAddMode();

        edtEditEventDate.setOnClickListener(v -> showDatePicker());
        btnUpdateEventInfo.setOnClickListener(v -> updateEventDetails());

        btnAddSession.setOnClickListener(v -> saveOrUpdateSession());
        btnCancelEdit.setOnClickListener(v -> resetFormToAddMode());

        searchViewSession.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                loadSessions(dbHelper.searchSessions(eventId, query));
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                loadSessions(dbHelper.searchSessions(eventId, newText));
                return true;
            }
        });

        // Short click on Session -> Edit Session or Show QR Code
        listViewSessions.setOnItemClickListener((parent, view, position, id) -> {
            HashMap<String, String> selectedSession = sessionList.get(position);
            String[] options = {"Edit Session", "Show QR Code"};

            new AlertDialog.Builder(this)
                    .setTitle(selectedSession.get("name"))
                    .setItems(options, (dialog, which) -> {
                        if (which == 0) {
                            startEditingSession(selectedSession);
                        } else {
                            showQRCodeDialog(selectedSession);
                        }
                    })
                    .show();
        });

        // Long press on Session -> DELETE
        listViewSessions.setOnItemLongClickListener((parent, view, position, id) -> {
            HashMap<String, String> selectedSession = sessionList.get(position);
            int sessionId = Integer.parseInt(selectedSession.get("id"));

            new AlertDialog.Builder(this)
                    .setTitle("Delete Session")
                    .setMessage("Are you sure you want to delete session '" + selectedSession.get("name") + "'?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        if (dbHelper.deleteSession(sessionId)) {
                            Toast.makeText(this, "Session deleted!", Toast.LENGTH_SHORT).show();
                            if (editingSessionId == sessionId) {
                                resetFormToAddMode();
                            }
                            loadSessions();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            return true;
        });

        loadSessions();
    }

    private void loadEventInfo() {
        HashMap<String, String> event = dbHelper.getEventById(eventId);
        if (!event.isEmpty()) {
            eventName = event.get("name");
            eventDate = event.get("date");
            edtEditEventName.setText(eventName);
            edtEditEventDate.setText(eventDate);
            edtEditEventLocation.setText(event.get("location"));

            int typePos = eventTypeAdapter.getPosition(event.get("type"));
            if (typePos >= 0) {
                spinnerEditEventType.setSelection(typePos);
            }

            String status = event.get("status");
            if ("Completed".equalsIgnoreCase(status)) {
                rgEditEventStatus.check(R.id.rbEventCompleted);
            } else if ("Cancelled".equalsIgnoreCase(status)) {
                rgEditEventStatus.check(R.id.rbEventCancelled);
            } else {
                rgEditEventStatus.check(R.id.rbEventUpcoming);
            }
        }
        tvEventTitle.setText("Edit: " + (eventName != null ? eventName : "Event"));
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String formattedDate = String.format(Locale.US, "%02d/%02d/%04d", dayOfMonth, month + 1, year);
            edtEditEventDate.setText(formattedDate);
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void updateEventDetails() {
        String newName = edtEditEventName.getText().toString().trim();
        String newDate = edtEditEventDate.getText().toString().trim();
        String newLocation = edtEditEventLocation.getText().toString().trim();
        String newType = spinnerEditEventType.getSelectedItem().toString();

        String newStatus = "Upcoming";
        int checkedEventStatusId = rgEditEventStatus.getCheckedRadioButtonId();
        if (checkedEventStatusId == R.id.rbEventCompleted) {
            newStatus = "Completed";
        } else if (checkedEventStatusId == R.id.rbEventCancelled) {
            newStatus = "Cancelled";
        }

        if (newName.isEmpty()) {
            edtEditEventName.setError("Please enter event name!");
            return;
        }
        if (newDate.isEmpty()) {
            edtEditEventDate.setError("Please select date!");
            return;
        }
        if (newLocation.isEmpty()) {
            edtEditEventLocation.setError("Please enter location!");
            return;
        }

        HashMap<String, String> oldEvent = dbHelper.getEventById(eventId);
        String organiser = oldEvent.get("organiser") != null ? oldEvent.get("organiser") : "Admin";
        String desc = oldEvent.get("description") != null ? oldEvent.get("description") : "";
        String email = oldEvent.get("email") != null ? oldEvent.get("email") : "";
        String phone = oldEvent.get("phone") != null ? oldEvent.get("phone") : "";

        if (dbHelper.updateEvent(eventId, newName, newDate, newLocation, organiser, newType, newStatus, desc, email, phone)) {
            eventName = newName;
            eventDate = newDate;
            tvEventTitle.setText("Edit: " + eventName);
            Toast.makeText(this, "Event updated (" + newStatus + ")!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to update event!", Toast.LENGTH_SHORT).show();
        }
    }

    private void startEditingSession(HashMap<String, String> session) {
        editingSessionId = Integer.parseInt(session.get("id"));
        tvFormHeader.setText("EDIT SESSION");
        btnAddSession.setText("UPDATE SESSION");
        btnCancelEdit.setVisibility(View.VISIBLE);

        edtSessionName.setText(session.get("name"));
        edtSessionTime.setText(session.get("time"));
        edtSpeaker.setText(session.get("speaker"));
        edtRoom.setText(session.get("room"));
        edtSessionDescription.setText(session.get("description"));

        int spinnerPos = typeAdapter.getPosition(session.get("type"));
        if (spinnerPos >= 0) {
            spinnerType.setSelection(spinnerPos);
        }

        edtSessionName.requestFocus();
    }

    private void resetFormToAddMode() {
        editingSessionId = -1;
        tvFormHeader.setText("ADD NEW SESSION");
        btnAddSession.setText("ADD SESSION");
        btnCancelEdit.setVisibility(View.GONE);

        edtSessionName.setText("");
        edtSessionTime.setText("");
        edtSpeaker.setText("");
        edtRoom.setText("");
        edtSessionDescription.setText("");
        spinnerType.setSelection(0);
    }

    private void showQRCodeDialog(HashMap<String, String> session) {
        String speakerText = (session.get("speaker") == null || session.get("speaker").isEmpty()) ? "N/A" : session.get("speaker");
        String roomText = (session.get("room") == null || session.get("room").isEmpty()) ? "N/A" : session.get("room");
        String descText = (session.get("description") == null || session.get("description").isEmpty()) ? "None" : session.get("description");

        String qrData = "Session ID: " + session.get("id") +
                "\nName: " + session.get("name") +
                "\nTime: " + session.get("time") +
                "\nType: " + session.get("type") +
                "\nSpeaker: " + speakerText +
                "\nRoom: " + roomText;

        try {
            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            Bitmap bitmap = barcodeEncoder.encodeBitmap(qrData, BarcodeFormat.QR_CODE, 500, 500);

            LinearLayout container = new LinearLayout(this);
            container.setOrientation(LinearLayout.VERTICAL);
            container.setGravity(Gravity.CENTER_HORIZONTAL);
            container.setPadding(40, 30, 40, 20);

            ImageView imageView = new ImageView(this);
            imageView.setImageBitmap(bitmap);
            container.addView(imageView);

            TextView tvHint = new TextView(this);
            tvHint.setText("(Tap QR code to show session details)");
            tvHint.setTextColor(Color.parseColor("#64748B"));
            tvHint.setTextSize(12f);
            tvHint.setGravity(Gravity.CENTER);
            tvHint.setPadding(0, 12, 0, 8);
            container.addView(tvHint);

            TextView tvSessionDetails = new TextView(this);
            String detailText = "Session Name: " + session.get("name") +
                    "\nType: " + session.get("type") +
                    "\nTime: " + session.get("time") +
                    "\nSpeaker: " + speakerText +
                    "\nRoom: " + roomText +
                    "\nDescription: " + descText;
            tvSessionDetails.setText(detailText);
            tvSessionDetails.setTextColor(Color.parseColor("#1E293B"));
            tvSessionDetails.setTextSize(15f);
            tvSessionDetails.setBackgroundColor(Color.parseColor("#F1F5F9"));
            tvSessionDetails.setPadding(28, 20, 28, 20);
            tvSessionDetails.setVisibility(View.GONE);
            container.addView(tvSessionDetails);

            // Bấm vào mã QR -> Hiện/ẩn thông tin Session
            imageView.setOnClickListener(v -> {
                if (tvSessionDetails.getVisibility() == View.GONE) {
                    tvSessionDetails.setVisibility(View.VISIBLE);
                    tvHint.setText("(Tap QR code to hide details)");
                } else {
                    tvSessionDetails.setVisibility(View.GONE);
                    tvHint.setText("(Tap QR code to show session details)");
                }
            });

            new AlertDialog.Builder(this)
                    .setTitle("Session QR Code")
                    .setView(container)
                    .setPositiveButton("Close", null)
                    .show();

        } catch (Exception e) {
            Toast.makeText(this, "Error generating QR code: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void saveOrUpdateSession() {
        String name = edtSessionName.getText().toString().trim();
        String time = edtSessionTime.getText().toString().trim();
        String speaker = edtSpeaker.getText().toString().trim();
        String room = edtRoom.getText().toString().trim();
        String description = edtSessionDescription.getText().toString().trim();
        String type = spinnerType.getSelectedItem().toString();

        if (name.isEmpty()) {
            edtSessionName.setError("Please enter session name!");
            return;
        }
        if (time.isEmpty()) {
            edtSessionTime.setError("Please enter time!");
            return;
        }

        if (editingSessionId == -1) {
            boolean success = dbHelper.insertSession(eventId, name, time, speaker, room, type, description);
            if (success) {
                Toast.makeText(this, "Session added successfully!", Toast.LENGTH_SHORT).show();
                resetFormToAddMode();
                loadSessions();
            } else {
                Toast.makeText(this, "Failed to add session!", Toast.LENGTH_SHORT).show();
            }
        } else {
            boolean updated = dbHelper.updateSession(editingSessionId, name, time, speaker, room, type, description);
            if (updated) {
                Toast.makeText(this, "Session updated successfully!", Toast.LENGTH_SHORT).show();
                resetFormToAddMode();
                loadSessions();
            } else {
                Toast.makeText(this, "Failed to update session!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void loadSessions() {
        loadSessions(dbHelper.getSessionsByEvent(eventId));
    }

    private void loadSessions(ArrayList<HashMap<String, String>> list) {
        sessionList = list;
        ArrayList<String> displayList = new ArrayList<>();

        for (HashMap<String, String> session : sessionList) {
            String speakerText = (session.get("speaker") == null || session.get("speaker").isEmpty()) ? "N/A" : session.get("speaker");
            String roomText = (session.get("room") == null || session.get("room").isEmpty()) ? "N/A" : session.get("room");

            String itemText = "• " + session.get("name") + " (" + session.get("type") + ")\n" +
                    "  Time: " + session.get("time") + "\n" +
                    "  Speaker: " + speakerText +
                    " | Room: " + roomText;
            displayList.add(itemText);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayList);
        listViewSessions.setAdapter(adapter);
    }
}