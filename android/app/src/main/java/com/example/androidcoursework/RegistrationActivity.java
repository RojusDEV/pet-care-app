package com.example.androidcoursework;

import static com.example.androidcoursework.Utils.CREATE_USER_URL;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.CalendarView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.time.LocalDate;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class RegistrationActivity extends AppCompatActivity {

    private LocalDate birthDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_registration);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        CalendarView calendarView = findViewById(R.id.calendarView);
        calendarView.setMaxDate(System.currentTimeMillis());
        calendarView.setOnDateChangeListener((view, year, month, day) -> birthDate = LocalDate.of(year, month + 1, day));
    }

    public void createClient(View view) {
        TextView username = findViewById(R.id.usernameField);
        TextView password = findViewById(R.id.passwordField);
        TextView repeatPassword = findViewById(R.id.repeatPasswordField);
        TextView name = findViewById(R.id.nameField);
        TextView surname = findViewById(R.id.surnameField);

        if (username.getText().toString().isBlank() || password.getText().toString().isBlank()
                || name.getText().toString().isBlank() || surname.getText().toString().isBlank()) {
            Toast.makeText(this, R.string.fill_all_fields, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!password.getText().toString().equals(repeatPassword.getText().toString())) {
            Toast.makeText(this, R.string.passwords_dont_match, Toast.LENGTH_SHORT).show();
            return;
        }

        Gson gson = new Gson();
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("username", username.getText().toString().trim());
        jsonObject.addProperty("password", password.getText().toString());
        jsonObject.addProperty("name", name.getText().toString().trim());
        jsonObject.addProperty("surname", surname.getText().toString().trim());
        if (birthDate != null) {
            jsonObject.addProperty("birthDate", birthDate.toString());
        }
        String info = gson.toJson(jsonObject);

        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(() -> {
            try {
                String response = Utils.sendRequest(CREATE_USER_URL, info, "POST");
                handler.post(() -> {
                    if (!response.equals("Error") && !response.isEmpty()) {
                        Toast.makeText(this, R.string.registration_success, Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, R.string.registration_failed, Toast.LENGTH_SHORT).show();
                    }
                });
            } catch (IOException e) {
                handler.post(() -> Toast.makeText(this, R.string.connection_failed, Toast.LENGTH_SHORT).show());
            }
        });
    }
}
