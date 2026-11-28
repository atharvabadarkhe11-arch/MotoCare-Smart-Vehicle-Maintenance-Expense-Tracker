package com.example.motocare.adapters;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.example.motocare.R;
import com.example.motocare.entities.Document;

import java.io.File;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DocumentAdapter extends RecyclerView.Adapter<DocumentAdapter.DocumentViewHolder> {

    private List<Document> documents = new ArrayList<>();
    private Context context;

    public DocumentAdapter(Context context) {
        this.context = context;
    }

    @NonNull
    @Override
    public DocumentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_document, parent, false);
        return new DocumentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DocumentViewHolder holder, int position) {
        Document doc = documents.get(position);
        holder.tvDocType.setText(doc.getDocumentType());

        if (doc.getDocumentNumber() != null && !doc.getDocumentNumber().isEmpty()) {
            holder.tvDocNumber.setText("No: " + doc.getDocumentNumber());
            holder.tvDocNumber.setVisibility(View.VISIBLE);
        } else {
            holder.tvDocNumber.setVisibility(View.GONE);
        }

        holder.tvExpiryDate.setText("Expires: " + doc.getExpiryDate());

        // Check file attachment
        if (doc.getFilePath() != null && !doc.getFilePath().isEmpty()) {
            holder.btnViewFile.setVisibility(View.VISIBLE);
            holder.btnViewFile.setOnClickListener(v -> openFile(doc.getFilePath()));
        } else {
            holder.btnViewFile.setVisibility(View.GONE);
        }

        // Check expiry status
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            Date expiryDate = sdf.parse(doc.getExpiryDate());
            Date today = new Date();

            if (expiryDate != null) {
                long diff = expiryDate.getTime() - today.getTime();
                long days = diff / (1000 * 60 * 60 * 24);

                if (days < 0) {
                    holder.tvStatus.setText("Expired");
                    holder.tvStatus.setBackgroundResource(R.drawable.badge_bg_expired);
                } else if (days <= 30) {
                    holder.tvStatus.setText("Expiring Soon");
                    holder.tvStatus.setBackgroundResource(R.drawable.badge_bg_warning);
                } else {
                    holder.tvStatus.setText("Valid");
                    holder.tvStatus.setBackgroundResource(R.drawable.badge_bg);
                }
            }
        } catch (ParseException e) {
            holder.tvStatus.setText("Unknown");
            holder.tvStatus.setBackgroundResource(R.drawable.badge_bg);
        }
    }

    private void openFile(String path) {
        try {
            File file = new File(path);
            if (!file.exists()) {
                Toast.makeText(context, "Attached file not found", Toast.LENGTH_SHORT).show();
                return;
            }

            Uri uri = FileProvider.getUriForFile(context, context.getPackageName() + ".fileprovider", file);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, context.getContentResolver().getType(uri));
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            context.startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(context, "File saved at " + path, Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public int getItemCount() {
        return documents.size();
    }

    public void setDocuments(List<Document> documents) {
        this.documents = documents;
        notifyDataSetChanged();
    }

    class DocumentViewHolder extends RecyclerView.ViewHolder {
        private TextView tvDocType, tvDocNumber, tvExpiryDate, tvStatus;
        private Button btnViewFile;

        public DocumentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDocType = itemView.findViewById(R.id.tvDocType);
            tvDocNumber = itemView.findViewById(R.id.tvDocNumber);
            tvExpiryDate = itemView.findViewById(R.id.tvExpiryDate);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnViewFile = itemView.findViewById(R.id.btnViewFile);
        }
    }
}
