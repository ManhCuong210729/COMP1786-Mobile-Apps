package com.example.eventmanageradmin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import java.util.ArrayList;
import java.util.HashMap;

public class EventListActivity extends AppCompatActivity {

    private ListView listViewEvents;
    private SearchView searchViewEvent;
    private Button btnAdvancedSearch;
    private DatabaseHelper dbHelper;
    private ArrayList<HashMap<String, String>> eventList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_list);

        dbHelper = new DatabaseHelper(this);
        listViewEvents = findViewById(R.id.listViewEvents);
        searchViewEvent = findViewById(R.id.searchViewEvent);
        btnAdvancedSearch = findViewById(R.id.btnAdvancedSearch);

        loadEvents(dbHelper.getAllEvents());

        // 1. Quick search by name / description while typing
        searchViewEvent.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                loadEvents(dbHelper.searchEvents(query));
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                loadEvents(dbHelper.searchEvents(newText));
                return true;
            }
        });

        // 2. Open Advanced Search Dialog
        btnAdvancedSearch.setOnClickListener(v -> showAdvancedSearchDialog());

        // Click to open Edit Event & Session Management
        listViewEvents.setOnItemClickListener((parent, view, position, id) -> {
            HashMap<String, String> selectedEvent = eventList.get(position);
            Intent intent = new Intent(EventListActivity.this, SessionActivity.class);
            intent.putExtra("EVENT_ID", Integer.parseInt(selectedEvent.get("id")));
            intent.putExtra("EVENT_NAME", selectedEvent.get("name"));
            intent.putExtra("EVENT_DATE", selectedEvent.get("date"));
            startActivity(intent);
        });

        // Long press to delete Event
        listViewEvents.setOnItemLongClickListener((parent, view, position, id) -> {
            HashMap<String, String> selectedEvent = eventList.get(position);
            int eventId = Integer.parseInt(selectedEvent.get("id"));

            new AlertDialog.Builder(this)
                    .setTitle("Delete Event")
                    .setMessage("Are you sure you want to delete '" + selectedEvent.get("name") + "'?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        if (dbHelper.deleteEvent(eventId)) {
                            Toast.makeText(this, "Deleted successfully!", Toast.LENGTH_SHORT).show();
                            loadEvents(dbHelper.getAllEvents());
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Tự động làm mới danh sách (cập nhật Status, Tên, Ngày, Số Session) khi quay lại màn hình này
        String currentQuery = searchViewEvent.getQuery().toString().trim();
        if (currentQuery.isEmpty()) {
            loadEvents(dbHelper.getAllEvents());
        } else {
            loadEvents(dbHelper.searchEvents(currentQuery));
        }
    }

    private void showAdvancedSearchDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Advanced Search");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 20);

        final EditText edtSearchDate = new EditText(this);
        edtSearchDate.setHint("Date (e.g., 25/12/2026)");
        layout.addView(edtSearchDate);

        final EditText edtSearchLocation = new EditText(this);
        edtSearchLocation.setHint("Location / Organizer");
        layout.addView(edtSearchLocation);

        builder.setView(layout);

        builder.setPositiveButton("Search", (dialog, which) -> {
            String date = edtSearchDate.getText().toString().trim();
            String location = edtSearchLocation.getText().toString().trim();
            loadEvents(dbHelper.advancedSearchEvents(date, location));
        });

        builder.setNegativeButton("Reset (Show All)", (dialog, which) -> loadEvents(dbHelper.getAllEvents()));

        builder.show();
    }

    private void loadEvents(ArrayList<HashMap<String, String>> list) {
        eventList = list;
        EventAdapter adapter = new EventAdapter(this, eventList);
        listViewEvents.setAdapter(adapter);
    }
}