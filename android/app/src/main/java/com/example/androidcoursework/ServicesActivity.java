package com.example.androidcoursework;

import static com.example.androidcoursework.Utils.SEARCH_SERVICES_URL;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.DialogInterface;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.androidcoursework.model.Service;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServicesActivity extends AppCompatActivity {

    private static final String KEY_DATE_TIME = "date_time";

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
            .create();

    private LocalDateTime selectedDateTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_services);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        if (savedInstanceState != null && savedInstanceState.getString(KEY_DATE_TIME) != null) {
            setDateTime(LocalDateTime.parse(savedInstanceState.getString(KEY_DATE_TIME)));
        }
    }

    @Override
    protected void onPostCreate(Bundle savedInstanceState) {
        super.onPostCreate(savedInstanceState);
        // Field values are already restored here (e.g. after screen rotation)
        search(null);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (selectedDateTime != null) {
            outState.putString(KEY_DATE_TIME, selectedDateTime.toString());
        }
    }

    @Override
    protected void onDestroy() {
        executor.shutdown();
        super.onDestroy();
    }

    public void search(View view) {
        String url = buildSearchUrl();

        executor.execute(() -> {
            try {
                String response = Utils.sendRequest(url, null, "GET");
                handler.post(() -> showServices(response));
            } catch (IOException e) {
                handler.post(() -> Toast.makeText(this, R.string.connection_failed, Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void showServices(String response) {
        if (response.equals("Error")) {
            Toast.makeText(this, R.string.search_failed, Toast.LENGTH_SHORT).show();
            return;
        }

        Type serviceListType = new TypeToken<List<Service>>(){}.getType();
        List<Service> services = gson.fromJson(response, serviceListType);

        ListView servicesList = findViewById(R.id.servicesList);
        servicesList.setAdapter(new ServiceAdapter(this, services));
        servicesList.setEmptyView(findViewById(R.id.emptyText));
    }

    private String buildSearchUrl() {
        Uri.Builder url = Uri.parse(SEARCH_SERVICES_URL).buildUpon();

        addParam(url, "type", getSelected(R.id.typeSpinner, R.array.service_type_values));
        addParam(url, "species", getSelected(R.id.speciesSpinner, R.array.pet_species_values));
        addParam(url, "size", getSelected(R.id.sizeSpinner, R.array.pet_size_values));
        addParam(url, "duration", getSelected(R.id.durationSpinner, R.array.service_duration_values));
        addParam(url, "location", getSelected(R.id.locationSpinner, R.array.service_location_values));
        addParam(url, "minPrice", getFieldText(R.id.minPriceField));
        addParam(url, "maxPrice", getFieldText(R.id.maxPriceField));
        addParam(url, "city", getFieldText(R.id.cityField));
        addParam(url, "minRating", getFieldText(R.id.minRatingField));
        addParam(url, "sort", getSelected(R.id.sortSpinner, R.array.sort_values));

        if (selectedDateTime != null) {
            addParam(url, "dateTime", selectedDateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        }

        CheckBox availableOnly = findViewById(R.id.availableOnlyCheckBox);
        if (availableOnly.isChecked()) {
            addParam(url, "availableOnly", "true");
        }

        // Set when the screen is opened by tapping a company in MainActivity
        int companyId = getIntent().getIntExtra("company_id", 0);
        if (companyId > 0) {
            addParam(url, "companyId", String.valueOf(companyId));
        }

        return url.build().toString();
    }

    // Empty filters are not sent, so the backend ignores them
    private void addParam(Uri.Builder url, String name, String value) {
        if (!value.isEmpty()) {
            url.appendQueryParameter(name, value);
        }
    }

    // Returns the backend value for the selected label, or an empty string for "Visi"
    private String getSelected(int spinnerId, int valuesArray) {
        Spinner spinner = findViewById(spinnerId);
        return getResources().getStringArray(valuesArray)[spinner.getSelectedItemPosition()];
    }

    private String getFieldText(int fieldId) {
        EditText field = findViewById(fieldId);
        return field.getText().toString().trim();
    }

    public void pickDateTime(View view) {
        LocalDateTime initial = selectedDateTime != null ? selectedDateTime : LocalDateTime.now();

        // Month is 0-11 in DatePickerDialog, but 1-12 in LocalDateTime
        DatePickerDialog dateDialog = new DatePickerDialog(this, (picker, year, month, day) ->
                new TimePickerDialog(this, (timePicker, hour, minute) ->
                        setDateTime(LocalDateTime.of(year, month + 1, day, hour, minute)),
                        initial.getHour(), initial.getMinute(), true).show(),
                initial.getYear(), initial.getMonthValue() - 1, initial.getDayOfMonth());

        dateDialog.setButton(DialogInterface.BUTTON_NEUTRAL, getString(R.string.clear),
                (dialog, which) -> setDateTime(null));
        dateDialog.show();
    }

    private void setDateTime(LocalDateTime dateTime) {
        selectedDateTime = dateTime;
        Button dateButton = findViewById(R.id.dateButton);
        dateButton.setText(dateTime == null
                ? getString(R.string.pick_date_time)
                : dateTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
    }
}
