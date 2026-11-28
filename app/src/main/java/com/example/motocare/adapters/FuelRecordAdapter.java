package com.example.motocare.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.motocare.R;
import com.example.motocare.entities.FuelRecord;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class FuelRecordAdapter extends RecyclerView.Adapter<FuelRecordAdapter.FuelViewHolder> {

    private List<FuelRecord> fuelRecords = new ArrayList<>();

    @NonNull
    @Override
    public FuelViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_fuel_record, parent, false);
        return new FuelViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FuelViewHolder holder, int position) {
        FuelRecord record = fuelRecords.get(position);
        holder.tvDate.setText(record.getDate());
        holder.tvOdometer.setText(String.format(Locale.getDefault(), "Odo: %d km", record.getOdometerReading()));
        holder.tvFuelAmount.setText(String.format(Locale.getDefault(), "₹%.2f", record.getTotalAmount()));
        holder.tvFuelQuantity.setText(String.format(Locale.getDefault(), "%.2f Litres", record.getFuelQuantity()));
        holder.tvStation.setText(record.getStationName() != null && !record.getStationName().isEmpty()
                ? record.getStationName() : "Unknown Station");

        if (record.isFullTank()) {
            holder.tvFullTank.setVisibility(View.VISIBLE);
        } else {
            holder.tvFullTank.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return fuelRecords.size();
    }

    public void setFuelRecords(List<FuelRecord> fuelRecords) {
        this.fuelRecords = fuelRecords;
        notifyDataSetChanged();
    }

    class FuelViewHolder extends RecyclerView.ViewHolder {
        private TextView tvDate, tvOdometer, tvFuelAmount, tvFuelQuantity, tvStation, tvFullTank;

        public FuelViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvOdometer = itemView.findViewById(R.id.tvOdometer);
            tvFuelAmount = itemView.findViewById(R.id.tvFuelAmount);
            tvFuelQuantity = itemView.findViewById(R.id.tvFuelQuantity);
            tvStation = itemView.findViewById(R.id.tvStation);
            tvFullTank = itemView.findViewById(R.id.tvFullTank);
        }
    }
}
