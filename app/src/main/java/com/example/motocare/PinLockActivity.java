package com.example.motocare;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.motocare.utils.PinSecurityManager;
import com.google.android.material.textfield.TextInputEditText;

public class PinLockActivity extends AppCompatActivity {

    private TextInputEditText etPin;
    private Button btnUnlock;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pin_lock);

        etPin = findViewById(R.id.etPin);
        btnUnlock = findViewById(R.id.btnUnlock);

        btnUnlock.setOnClickListener(v -> unlockApp());
    }

    private void unlockApp() {
        String input = etPin.getText().toString().trim();
        if (TextUtils.isEmpty(input)) {
            Toast.makeText(this, "Please enter your PIN", Toast.LENGTH_SHORT).show();
            return;
        }

        if (PinSecurityManager.verifyPin(this, input)) {
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Incorrect PIN. Try again.", Toast.LENGTH_SHORT).show();
            etPin.setText("");
        }
    }
}
