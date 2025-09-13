package com.example.personalvacationtracker.ui;

import android.app.DatePickerDialog;
import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleEventObserver;
import androidx.lifecycle.ProcessLifecycleOwner;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.personalvacationtracker.MainActivity;
import com.example.personalvacationtracker.R;
import com.example.personalvacationtracker.helpers.DatePickerHelper;
import com.example.personalvacationtracker.helpers.VacationAdapter;
import com.example.personalvacationtracker.viewmodel.VacationViewModel;

import java.security.Key;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;

public class Home extends AppCompatActivity {

    private boolean isAuthenticated = true;
    private VacationViewModel vacationViewModel;
    private VacationAdapter vacationAdapter;


    //use phone's authentication method.
    private final ActivityResultLauncher<Intent> authenticationLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if(result.getResultCode() == RESULT_OK) {
                    isAuthenticated = true;
                }
                else {
                    new Handler().postDelayed(this::finish, 300);
                }

            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        //calls authenticateUser when screen goes from background to foreground.
        ProcessLifecycleOwner.get().getLifecycle().addObserver((LifecycleEventObserver) (source, event) -> {
            if(event == Lifecycle.Event.ON_START && !isAuthenticated) {
                authenticateUser();
            }
        });



        //button to navigate to EnterVacation
        Button addVacation = findViewById(R.id.addVacation);
        addVacation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Home.this, EnterVacation.class);
                startActivity(intent);
            }
        });


    }

    @Override
    protected void onResume() {
        super.onResume();

        RecyclerView recyclerView = findViewById(R.id.vacationRecyclerView);
        vacationAdapter = new VacationAdapter(this);
        recyclerView.setAdapter(vacationAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        vacationViewModel = new ViewModelProvider(this).get(VacationViewModel.class);

        EditText searchBox = findViewById(R.id.editTextSearchBar);

        vacationViewModel.getAllVacations().observe(this, vacations -> {
            vacationAdapter.setVacations(vacations);
        });

        searchBox.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();

                if(query.isEmpty()) {
                    vacationViewModel.getAllVacations().observe(Home.this, vacations -> {
                        vacationAdapter.setVacations(vacations);
                    });
                }
                else {
                    vacationViewModel.searchVacations(query).observe(Home.this, vacations -> {
                        vacationAdapter.setVacations(vacations);
                    });
                }
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
    }

    //triggers Android system's lock screen authentication
    private void authenticateUser() {
        KeyguardManager keyguardManager = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
        if(keyguardManager.isKeyguardSecure()) {
            Intent intent = keyguardManager.createConfirmDeviceCredentialIntent(
                    "Unlock Required", "Use PIN, pattern, or password");
            if(intent != null) {
                authenticationLauncher.launch(intent);
            }
        }
        else {
            Toast.makeText(this, "enable PIN, pattern, or password", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    //unauthenticates the user when the app is closed.
    @Override
    protected void onStop() {
        super.onStop();
        isAuthenticated = false;
    }

}