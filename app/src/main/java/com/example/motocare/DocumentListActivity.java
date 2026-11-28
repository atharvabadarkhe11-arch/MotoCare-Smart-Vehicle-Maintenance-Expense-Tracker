package com.example.motocare;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.motocare.adapters.DocumentAdapter;
import com.example.motocare.repositories.DocumentRepository;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class DocumentListActivity extends AppCompatActivity {

    private int vehicleId;
    private DocumentRepository documentRepository;
    private DocumentAdapter adapter;

    private RecyclerView rvDocuments;
    private FloatingActionButton fabAddDoc;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_document_list);

        vehicleId = getIntent().getIntExtra("VEHICLE_ID", -1);

        if (vehicleId == -1) {
            Toast.makeText(this, "Error loading documents", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        rvDocuments = findViewById(R.id.rvDocuments);
        fabAddDoc = findViewById(R.id.fabAddDoc);

        rvDocuments.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DocumentAdapter(this);
        rvDocuments.setAdapter(adapter);

        documentRepository = new DocumentRepository(getApplication());
        loadDocuments();

        fabAddDoc.setOnClickListener(v -> {
            Intent intent = new Intent(DocumentListActivity.this, AddDocumentActivity.class);
            intent.putExtra("VEHICLE_ID", vehicleId);
            startActivity(intent);
        });
    }

    private void loadDocuments() {
        documentRepository.getDocumentsForVehicle(vehicleId).observe(this, documents -> {
            if (documents != null) {
                adapter.setDocuments(documents);
            }
        });
    }
}
