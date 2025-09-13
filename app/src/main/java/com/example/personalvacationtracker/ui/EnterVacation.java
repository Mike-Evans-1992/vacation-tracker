package com.example.personalvacationtracker.ui;

import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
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

import com.example.personalvacationtracker.R;
import com.example.personalvacationtracker.entity.Excursion;
import com.example.personalvacationtracker.entity.VacationType;
import com.example.personalvacationtracker.helpers.DatePickerHelper;
import com.example.personalvacationtracker.helpers.ExcursionAdapter;
import com.example.personalvacationtracker.viewmodel.ExcursionViewModel;
import com.example.personalvacationtracker.viewmodel.VacationViewModel;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

public class EnterVacation extends AppCompatActivity {

    private EditText startDateEditText, endDateEditText, destinationEditText, hotelEditText;
    private Integer vacationId;
    private LocalDate selectedStartDate, selectedEndDate;
    private DatePickerHelper datePickerHelper;
    VacationViewModel vacationViewModel;
    ExcursionViewModel excursionViewModel;
    private ExcursionAdapter excursionAdapter;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy");
    private boolean isAuthenticated = true;
    private String startDate, endDate, selectedType;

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
        setContentView(R.layout.activity_enter_vacation);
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

        vacationViewModel = new ViewModelProvider(this).get(VacationViewModel.class);

        startDateEditText = findViewById(R.id.startDate);
        endDateEditText = findViewById(R.id.endDate);
        destinationEditText = findViewById(R.id.destination);
        hotelEditText = findViewById(R.id.hotel);
        Button addUpdateVacation = findViewById(R.id.addUpdateVacation);
        Button enterExcursionActivity = findViewById(R.id.enterExcursion);
        Button sendSMS = findViewById(R.id.sendSMS);

        Spinner vacationTypes = findViewById(R.id.spinner);
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        vacationTypes.setAdapter(typeAdapter);

        //get the spinner going
        vacationViewModel.getAllTypes().observe(this, types -> {
            typeAdapter.clear();
            typeAdapter.add("Select a vacation type:");

            for(VacationType type : types) {
                if(typeAdapter.getPosition(type.getTypeName()) == -1) {
                    typeAdapter.add(type.getTypeName());
                }
            }
            typeAdapter.notifyDataSetChanged();

            if(selectedType != null && !selectedType.isEmpty()) {
                int spinnerPosition = typeAdapter.getPosition(selectedType);
                if(spinnerPosition >= 0) {
                    vacationTypes.setSelection(spinnerPosition);
                }
            }
        });

        //select and show date in edit text boxes for start date and end date
        datePickerHelper = new DatePickerHelper();
        startDateEditText.setOnClickListener(v -> datePickerHelper.showDatePicker(this, (date, formattedDate) -> {
            selectedStartDate = date;
            startDateEditText.setText(formattedDate);
        }));
        endDateEditText.setOnClickListener(v -> datePickerHelper.showDatePicker(this, (date, formattedDate) -> {
            selectedEndDate = date;
            endDateEditText.setText(formattedDate);
        }));


        Intent intent = getIntent();
        //get vacation details from Home screen when vacation is selected.
        if(intent != null) {
            vacationId = intent.getIntExtra("vacation_id", 0);
            String destination = intent.getStringExtra("destination");
            String hotelName = intent.getStringExtra("hotel_name");
            startDate = intent.getStringExtra("start_date");
            endDate = intent.getStringExtra("end_date");
            selectedType = intent.getStringExtra("vacation_type");

            destinationEditText.setText(destination);
            hotelEditText.setText(hotelName);
            startDateEditText.setText(startDate);
            endDateEditText.setText(endDate);

            if(startDate != null && !startDate.isEmpty()) {
                selectedStartDate = LocalDate.parse(startDate, formatter);
            }
            if(endDate != null && !endDate.isEmpty()) {
                selectedEndDate = LocalDate.parse(endDate, formatter);
            }

        }

        RecyclerView recyclerView = findViewById(R.id.excursionRecyclerView);
        excursionAdapter = new ExcursionAdapter(this, startDate, endDate);
        recyclerView.setAdapter(excursionAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        excursionViewModel = new ViewModelProvider(this).get(ExcursionViewModel.class);

        excursionViewModel.getExcursionsForVacation(vacationId).observe(this, excursions -> {
            excursionAdapter.setExcursions(excursions);
        });



        //add or update vacation button
        addUpdateVacation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Object selectedItem = vacationTypes.getSelectedItem();
                selectedType = (selectedItem != null) ? selectedItem.toString() : "select a vacation type";

                if (selectedType.equals("Select a vacation type:")) {
                    Toast.makeText(EnterVacation.this, "Please select a vacation type.", Toast.LENGTH_SHORT).show();
                    return;
                }

                if(selectedStartDate != null && selectedEndDate != null && selectedEndDate.isBefore(selectedStartDate)) {
                    Toast.makeText(EnterVacation.this, "Start date must be before end date", Toast.LENGTH_LONG).show();
                }
                else {
                    vacationViewModel.saveVacation(
                            vacationId,
                            destinationEditText.getText().toString(),
                            hotelEditText.getText().toString(),
                            selectedStartDate,
                            selectedEndDate,
                            selectedType

                    );
                    Toast.makeText(EnterVacation.this, "Vacation saved", Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(EnterVacation.this, Home.class);
                    //intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                }

            }
        });

        //navigate to EnterExcursion
        enterExcursionActivity.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(EnterVacation.this, EnterExcursion.class);
                intent.putExtra("vacationId", vacationId);
                intent.putExtra("start_date", startDate);
                intent.putExtra("end_date", endDate);
                enterExcursionActivityLauncher.launch(intent);
            }
        });

        //send vacation details through SMS
        sendSMS.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                excursionViewModel.getExcursionsForVacation(vacationId).observe(EnterVacation.this, excursions -> {
                    sendVacationReport(
                            selectedType,
                            destinationEditText.getText().toString(),
                            hotelEditText.getText().toString(),
                            startDateEditText.getText().toString(),
                            endDateEditText.getText().toString(),
                            excursions
                    );
                });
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

    //create report to text to people with vacation details
    private void sendVacationReport(String selectedType, String destination, String hotelName, String startDate, String endDate, List<Excursion> excursions) {
        StringBuilder reportBuilder = new StringBuilder();

        String timestamp = java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy"));
        reportBuilder.append("Vacation Details - Generated on ").append(timestamp).append("\n\n");

        reportBuilder.append("Vacation Type: ").append(selectedType).append("\n");
        reportBuilder.append("Destination: ").append(destination).append("\n");
        reportBuilder.append("Hotel: ").append(hotelName).append("\n");
        reportBuilder.append("Dates: ").append(startDate).append(" to ").append(endDate).append("\n\n");

        reportBuilder.append("Excursions:\n");
        reportBuilder.append("__________________________\n");
        reportBuilder.append(String.format("%-30s %-12s\n", "Title", "Date"));
        reportBuilder.append("__________________________\n");

        for(Excursion excursion : excursions) {
            reportBuilder.append(String.format("%-20s %-12s\n",
                    excursion.getExcursionName(),
                    excursion.getExcursionDate().format(DateTimeFormatter.ofPattern("MM/dd/yy"))
            ));
        }

        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("smsto:"));
        intent.putExtra("sms_body", reportBuilder.toString());
        startActivity(intent);
    }

    private final ActivityResultLauncher<Intent> enterExcursionActivityLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    excursionViewModel.getExcursionsForVacation(vacationId).observe(this, excursionAdapter::setExcursions);
                }
            });
    //unauthenticates the user when the app is closed.
    @Override
    protected void onStop() {
        super.onStop();
        isAuthenticated = false;
    }

}