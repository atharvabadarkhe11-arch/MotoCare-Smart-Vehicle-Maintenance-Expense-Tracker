package com.example.motocare;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.motocare.adapters.EmergencyAdapter;
import com.example.motocare.entities.EmergencyContact;
import com.example.motocare.repositories.EmergencyContactRepository;

import java.util.ArrayList;
import java.util.List;

public class EmergencyAssistanceActivity extends AppCompatActivity {

    private EmergencyContactRepository repository;
    private EmergencyAdapter adapter;

    private Button btnDialPolice;
    private RecyclerView rvEmergencyContacts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emergency_assistance);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        btnDialPolice = findViewById(R.id.btnDialPolice);
        rvEmergencyContacts = findViewById(R.id.rvEmergencyContacts);

        repository = new EmergencyContactRepository(getApplication());

        rvEmergencyContacts.setLayoutManager(new LinearLayoutManager(this));
        adapter = new EmergencyAdapter(this);
        rvEmergencyContacts.setAdapter(adapter);

        btnDialPolice.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:112"));
            startActivity(intent);
        });

        loadContacts();
    }

    private void loadContacts() {
        repository.getAllContacts().observe(this, contacts -> {
            if (contacts != null && !contacts.isEmpty()) {
                adapter.setContacts(contacts);
            } else {
                // Populate default emergency RSA contacts
                List<EmergencyContact> defaults = new ArrayList<>();

                EmergencyContact c1 = new EmergencyContact();
                c1.setName("National Roadside Assistance (RSA)");
                c1.setRelationship("RSA Service");
                c1.setPhoneNumber("18001035577");
                defaults.add(c1);

                EmergencyContact c2 = new EmergencyContact();
                c2.setName("Highway Emergency Helpline");
                c2.setRelationship("Emergency Highway");
                c2.setPhoneNumber("1033");
                defaults.add(c2);

                adapter.setContacts(defaults);
            }
        });
    }
}
