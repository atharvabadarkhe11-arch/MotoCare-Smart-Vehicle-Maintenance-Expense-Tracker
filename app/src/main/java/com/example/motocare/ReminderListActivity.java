package com.example.motocare;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.motocare.adapters.ReminderAdapter;
import com.example.motocare.repositories.ReminderRepository;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class ReminderListActivity extends AppCompatActivity {

    private ReminderRepository reminderRepository;
    private ReminderAdapter adapter;

    private RecyclerView rvReminders;
    private FloatingActionButton fabAddReminder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reminder_list);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        rvReminders = findViewById(R.id.rvReminders);
        fabAddReminder = findViewById(R.id.fabAddReminder);

        reminderRepository = new ReminderRepository(getApplication());

        rvReminders.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ReminderAdapter(this, reminderRepository);
        rvReminders.setAdapter(adapter);

        loadReminders();

        fabAddReminder.setOnClickListener(v -> {
            Intent intent = new Intent(ReminderListActivity.this, AddReminderActivity.class);
            startActivity(intent);
        });
    }

    private void loadReminders() {
        reminderRepository.getAllReminders().observe(this, reminders -> {
            if (reminders != null) {
                adapter.setReminders(reminders);
            }
        });
    }
}
