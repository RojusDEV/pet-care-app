package com.example.androidcoursework;

import static com.example.androidcoursework.Utils.GET_CLIENT;
import static com.example.androidcoursework.Utils.GET_COMPANIES;
import static com.example.androidcoursework.Utils.GET_EMPLOYEE;
import static com.example.androidcoursework.Utils.VALIDATE_USER_URL;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.androidcoursework.model.Company;
import com.example.androidcoursework.model.User;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Intent intent = getIntent();

        GsonBuilder build = new GsonBuilder();
        build.registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter());
        Gson gson = build.setPrettyPrinting().create();
        User currentUser = gson.fromJson(intent.getStringExtra("userResponse"), User.class);
        userId = currentUser.getId();


        Executor executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(()->{
            try {
                String response = Utils.sendRequest(GET_COMPANIES, null, "GET");
                System.out.println(response);
                handler.post(() -> {
                    if(!response.equals("Error")) {
                        // mums ateis atsakymas tokia struktura [{},{},{} .. {}]

                        GsonBuilder gsonBuilder = new GsonBuilder();
                        gsonBuilder.registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter());
                        Gson gsonAllCompanies = gsonBuilder.setPrettyPrinting().create();  //sukuriam builderi

                        Type companiesListType = new TypeToken<List<Company>>(){}.getType();
                        List<Company> companiesListFromJson = gsonAllCompanies.fromJson(response, companiesListType);

                        //Reikia dabar mano ta companay sarasiuka atvaizduoti list view elemente.

                        ListView companies = findViewById(R.id.companyList);

                        CompanyAdapter adapter = new CompanyAdapter(this, companiesListFromJson);
                        companies.setAdapter(adapter);

                        companies.setOnItemClickListener((parent, view, position, id) -> {
                            System.out.println(companiesListFromJson.get(position));
                            Intent intent1 = new Intent(MainActivity.this, ServicesActivity.class);
                            intent1.putExtra("company_id", companiesListFromJson.get(position).getId());
                            startActivity(intent1);
                        });

                    }
                });
            } catch (IOException e) {
                handler.post(() -> Toast.makeText(MainActivity.this, R.string.connection_failed, Toast.LENGTH_SHORT).show());
            }


        });


//        executor.execute(() -> {
//            try {
//                String responseC = Utils.sendRequest(GET_CLIENT+userId, null, "GET");
//                String responseE = Utils.sendRequest(GET_EMPLOYEE+userId, null, "GET");
//
//                handler.post(() -> {
//                    if () {
//
//                    }
//                });
//            } catch (IOException e) {
//                handler.post(() -> Toast.makeText(LoginActivity.this, R.string.connection_failed, Toast.LENGTH_SHORT).show());
//            }
//        });
    }

    private void openLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    public void logout(View view) {
        new SessionManager(this).clearSession();
        openLogin();
    }
}
