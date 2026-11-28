package com.example.motocare.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.motocare.R;
import com.example.motocare.entities.ServiceRecord;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ServiceRecordAdapter extends RecyclerView.Adapter<ServiceRecordAdapter.ServiceViewHolder> {

    private List<ServiceRecord> serviceRecords = new ArrayList<>();

    @NonNull
    @Override
    public ServiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_service_record, parent, false);
        return new ServiceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ServiceViewHolder holder, int position) {
        ServiceRecord record = serviceRecords.get(position);
        holder.tvServiceDate.setText(record.getServiceDate());
        holder.tvServiceOdo.setText(String.format(Locale.getDefault(), "Odo: %d km", record.getOdometerReading()));
        holder.tvServiceType.setText(record.getServiceType());
        holder.tvServiceCost.setText(String.format(Locale.getDefault(), "₹%.2f", record.getServiceCost()));
        holder.tvGarage.setText(record.getGarageName() != null && !record.getGarageName().isEmpty()
                ? record.getGarageName() : "Unknown Garage");
    }

    @Override
    public int getItemCount() {
        return serviceRecords.size();
    }

    public void setServiceRecords(List<ServiceRecord> serviceRecords) {
        this.serviceRecords = serviceRecords;
        notifyDataSetChanged();
    }

    class ServiceViewHolder extends RecyclerView.ViewHolder {
        private TextView tvServiceDate, tvServiceOdo, tvServiceType, tvServiceCost, tvGarage;

        public ServiceViewHolder(@NonNull View itemView) {
            super(itemView);
            tvServiceDate = itemView.findViewById(R.id.tvServiceDate);
            tvServiceOdo = itemView.findViewById(R.id.tvServiceOdo);
            tvServiceType = itemView.findViewById(R.id.tvServiceType);
            tvServiceCost = itemView.findViewById(R.id.tvServiceCost);
            tvGarage = itemView.findViewById(R.id.tvGarage);
        }
    }
}
