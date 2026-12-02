package com.example.eventmanageradmin;

import android.Manifest;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText edtName, edtDate, edtLocation, edtDescription, edtEmail, edtPhone;
    private Button btnSave, btnViewList, btnUploadCloud, btnGetLocation;
    private DatabaseHelper dbHelper;
    private FusedLocationProviderClient fusedLocationClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // View Binding / Mapping
        edtName = findViewById(R.id.edtName);
        edtDate = findViewById(R.id.edtDate);
        edtLocation = findViewById(R.id.edtLocation);
        edtDescription = findViewById(R.id.edtDescription);
        edtEmail = findViewById(R.id.edtEmail);
        edtPhone = findViewById(R.id.edtPhone);
        btnSave = findViewById(R.id.btnSave);
        btnViewList = findViewById(R.id.btnViewList);
        btnUploadCloud = findViewById(R.id.btnUploadCloud);
        btnGetLocation = findViewById(R.id.btnGetLocation);

        // Open Calendar DatePicker when tapping Date field
        edtDate.setOnClickListener(v -> showDatePicker());

        // Auto-detect GPS Location action
        btnGetLocation.setOnClickListener(v -> getCurrentLocation());

        // Navigate to Event List screen
        btnViewList.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, EventListActivity.class);
            startActivity(intent);
        });

        // Save Event action
        btnSave.setOnClickListener(v -> handleSaveEvent());

        // Upload Data to Cloud action (Feature e)
        btnUploadCloud.setOnClickListener(v -> uploadDataToCloud());
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String formattedDate = String.format(
                            Locale.US,
                            "%02d/%02d/%04d",
                            selectedDay,
                            selectedMonth + 1,
                            selectedYear
                    );
                    edtDate.setText(formattedDate);
                    edtDate.setError(null);
                },
                year, month, day
        );
        datePickerDialog.show();
    }

    // --- FEATURE F: AUTO-DETECT LOCATION VIA GPS (FRESH LOCATION REQUEST) ---
    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 100);
            return;
        }

        Toast.makeText(this, "Detecting your location...", Toast.LENGTH_SHORT).show();

        LocationRequest locationRequest = LocationRequest.create()
                .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                .setInterval(1000)
                .setNumUpdates(1);

        fusedLocationClient.requestLocationUpdates(locationRequest, new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                Location location = locationResult.getLastLocation();
                if (location != null) {
                    try {
                        Geocoder geocoder = new Geocoder(MainActivity.this, Locale.ENGLISH);
                        List<Address> addresses = geocoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1);

                        if (addresses != null && !addresses.isEmpty()) {
                            Address obj = addresses.get(0);
                            String fullAddress = obj.getLocality() != null ? obj.getLocality() + ", " + obj.getCountryName() : obj.getAddressLine(0);
                            edtLocation.setText(fullAddress);
                            Toast.makeText(MainActivity.this, "Location detected!", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        edtLocation.setText(location.getLatitude() + ", " + location.getLongitude());
                    }
                } else {
                    Toast.makeText(MainActivity.this, "Unable to get GPS location. Please enable Location on device.", Toast.LENGTH_LONG).show();
                }
            }
        }, getMainLooper());
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            getCurrentLocation();
        } else {
            Toast.makeText(this, "Location permission denied!", Toast.LENGTH_SHORT).show();
        }
    }

    private void handleSaveEvent() {
        String name = edtName.getText().toString().trim();
        String date = edtDate.getText().toString().trim();
        String location = edtLocation.getText().toString().trim();
        String description = edtDescription.getText().toString().trim();
        String email = edtEmail.getText().toString().trim();
        String phone = edtPhone.getText().toString().trim();

        // 1. Validate required fields
        if (name.isEmpty()) {
            edtName.setError("Please enter event name!");
            edtName.requestFocus();
            return;
        }
        if (date.isEmpty()) {
            edtDate.setError("Please select date!");
            Toast.makeText(this, "Please select an event date!", Toast.LENGTH_SHORT).show();
            return;
        }
        if (location.isEmpty()) {
            edtLocation.setError("Please enter location!");
            edtLocation.requestFocus();
            return;
        }

        // 2. Validate date format (DD/MM/YYYY)
        if (!date.matches("^\\d{2}/\\d{2}/\\d{4}$")) {
            edtDate.setError("Date format must be DD/MM/YYYY");
            return;
        }

        // 3. Validate Email format (if provided)
        if (!email.isEmpty() && !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError("Invalid email address!");
            edtEmail.requestFocus();
            return;
        }

        // 4. Check duplicate Event Name and Date
        if (dbHelper.isEventExists(name, date)) {
            Toast.makeText(this, "Error: An event with the same name and date already exists!", Toast.LENGTH_LONG).show();
            return;
        }

        // 5. Confirmation Dialog before saving
        String confirmMsg = "Name: " + name + "\nDate: " + date + "\nLocation: " + location +
                "\nDescription: " + (description.isEmpty() ? "None" : description) +
                "\nEmail: " + (email.isEmpty() ? "None" : email) +
                "\nPhone: " + (phone.isEmpty() ? "None" : phone);

        new AlertDialog.Builder(this)
                .setTitle("Confirm Details")
                .setMessage(confirmMsg)
                .setPositiveButton("Confirm & Save", (dialog, which) -> {
                    boolean success = dbHelper.insertEvent(name, date, location, description, email, phone);
                    if (success) {
                        Toast.makeText(MainActivity.this, "Event saved successfully!", Toast.LENGTH_SHORT).show();
                        clearForm();
                    } else {
                        Toast.makeText(MainActivity.this, "Failed to save event!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Edit", null)
                .show();
    }

    // --- FEATURE E: UPLOAD TO CLOUD WEB SERVICE ---

    private boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }

    private void uploadDataToCloud() {
        if (!isNetworkAvailable()) {
            Toast.makeText(this, "Error: No internet connection! Please check Wi-Fi/Mobile Data.", Toast.LENGTH_LONG).show();
            return;
        }

        JSONArray jsonData = dbHelper.getEventsAndSessionsJson();
        if (jsonData == null || jsonData.length() == 0) {
            Toast.makeText(this, "No event data available to upload!", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, "Syncing data to Cloud...", Toast.LENGTH_SHORT).show();

        new Thread(() -> {
            try {
                int successCount = 0;

                for (int i = 0; i < jsonData.length(); i++) {
                    JSONObject rawObj = jsonData.getJSONObject(i);
                    JSONObject eventToSend = rawObj.has("0") ? rawObj.getJSONObject("0") : rawObj;

                    JSONObject cleanObj = new JSONObject(eventToSend.toString());
                    cleanObj.remove("id");

                    URL url = new URL("https://6ad2236166cd28aed82dad70.mockapi.io/events");
                    HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                    conn.setRequestMethod("POST");
                    conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                    conn.setDoOutput(true);

                    OutputStream os = conn.getOutputStream();
                    os.write(cleanObj.toString().getBytes("UTF-8"));
                    os.close();

                    int responseCode = conn.getResponseCode();
                    if (responseCode == 200 || responseCode == 201) {
                        successCount++;
                    }
                    conn.disconnect();
                }

                int finalSuccessCount = successCount;
                runOnUiThread(() -> {
                    if (finalSuccessCount > 0) {
                        Toast.makeText(MainActivity.this, "Successfully synced " + finalSuccessCount + " event(s) to Cloud!", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(MainActivity.this, "Cloud sync failed!", Toast.LENGTH_LONG).show();
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private void clearForm() {
        edtName.setText("");
        edtDate.setText("");
        edtLocation.setText("");
        edtDescription.setText("");
        edtEmail.setText("");
        edtPhone.setText("");
        edtName.requestFocus();
    }
}