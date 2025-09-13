package com.example.personalvacationtracker.ui;

import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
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

import com.example.personalvacationtracker.R;
import com.example.personalvacationtracker.helpers.DatePickerHelper;
import com.example.personalvacationtracker.viewmodel.ExcursionViewModel;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class EnterExcursion extends AppCompatActivity {

    private boolean isAuthenticated = true;
    private EditText excursionNameEditText, excursionDateEditText;
    private Integer vacationId, excursionId;
    private LocalDate selectedExcursionDate, startDate, endDate;
    ExcursionViewModel excursionViewModel;
    private DatePickerHelper datePickerHelper;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy");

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
        setContentView(R.layout.activity_enter_excursion);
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

        excursionViewModel = new ViewModelProvider(this).get(ExcursionViewModel.class);

        excursionNameEditText = findViewById(R.id.excursionName);
        excursionDateEditText = findViewById(R.id.excursionDate);
        Button addUpdateExcursion = findViewById(R.id.addUpdateExcursion);

        datePickerHelper = new DatePickerHelper();
        excursionDateEditText.setOnClickListener(v -> datePickerHelper.showDatePicker(this, (date, formattedDate) -> {
            selectedExcursionDate = date;
            excursionDateEditText.setText(formattedDate);
        }));

        //get vacationId from Enter Vacation activity
        Intent intent = getIntent();
        if(intent != null) {
            vacationId = intent.getIntExtra("vacationId", 0);
            String vacationStartDate = intent.getStringExtra("start_date");
            String vacationEndDate = intent.getStringExtra("end_date");

            excursionId = intent.getIntExtra("excursionId", 0);
            String excursionName = intent.getStringExtra("excursion_name");
            String excursionDate = intent.getStringExtra("excursion_date");

            excursionNameEditText.setText(excursionName);
            excursionDateEditText.setText(excursionDate);

            startDate = LocalDate.parse(vacationStartDate, formatter);
            endDate = LocalDate.parse(vacationEndDate, formatter);

            if(excursionDate != null && !excursionDate.isEmpty()) {
                selectedExcursionDate = LocalDate.parse(excursionDate, formatter);
            }

            Log.d("EnterExcursion", "Vacation ID: " + vacationId);
            Log.d("EnterExcursion", "Start Date: " + startDate);
            Log.d("EnterExcursion", "End Date: " + endDate);
        }

        addUpdateExcursion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(selectedExcursionDate != null && (selectedExcursionDate.isBefore(startDate) || selectedExcursionDate.isAfter(endDate))) {
                    Toast.makeText(EnterExcursion.this, "Excursion date must be within the vacation dates", Toast.LENGTH_LONG).show();
                }
                else {
                    excursionViewModel.saveExcursion(
                            excursionId,
                            excursionNameEditText.getText().toString(),
                            selectedExcursionDate,
                            vacationId
                    );
                    Toast.makeText(EnterExcursion.this, "Excursion saved", Toast.LENGTH_SHORT).show();

                    setResult(RESULT_OK);
                    finish();
                }
            }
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