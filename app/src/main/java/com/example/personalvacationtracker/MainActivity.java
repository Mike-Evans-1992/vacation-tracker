package com.example.personalvacationtracker;

import android.app.KeyguardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContract;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.example.personalvacationtracker.dao.VacationTypeDao;
import com.example.personalvacationtracker.database.AppDatabase;
import com.example.personalvacationtracker.entity.VacationType;
import com.example.personalvacationtracker.ui.EnterVacation;
import com.example.personalvacationtracker.ui.Home;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    List<String> defaultTypes = Arrays.asList("Cruise", "Getaway", "All-Inclusive");

    private final ActivityResultLauncher<Intent> authenticationLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if(result.getResultCode() == RESULT_OK) {
                    navigateToHome();
                }
                else {
                    new Handler().postDelayed(this::finish, 300);
                }

            });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        authenticateUser();

        Executors.newSingleThreadExecutor().execute(() -> {
            VacationTypeDao dao = AppDatabase.getDatabase(getApplicationContext()).vacationTypeDao();
            for (String type : defaultTypes) {
                dao.insert(new VacationType(type));
            }
        });

    }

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

    private void navigateToHome() {
        Intent intent = new Intent(MainActivity.this, Home.class);
        startActivity(intent);
        finish();
    }


}