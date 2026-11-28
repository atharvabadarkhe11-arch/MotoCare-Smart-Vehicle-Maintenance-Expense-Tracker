package com.example.motocare.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.motocare.R;
import com.example.motocare.entities.Vehicle;

import java.util.ArrayList;
import java.util.List;

public class VehicleAdapter extends RecyclerView.Adapter<VehicleAdapter.VehicleViewHolder> {

    private List<Vehicle> vehicles = new ArrayList<>();
    private Context context;

    public VehicleAdapter(Context context) {
        this.context = context;
    }

    @NonNull
    @Override
    public VehicleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_vehicle, parent, false);
        return new VehicleViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VehicleViewHolder holder, int position) {
        Vehicle vehicle = vehicles.get(position);
        holder.tvVehicleName.setText(vehicle.getName() + " (" + vehicle.getModel() + ")");
        holder.tvVehicleRegNo.setText(vehicle.getRegistrationNumber());

        if (holder.tvFuelBadge != null) {
            holder.tvFuelBadge.setText(vehicle.getFuelType() != null ? vehicle.getFuelType() : "Petrol");
        }
        if (holder.tvOdoBadge != null) {
            holder.tvOdoBadge.setText(vehicle.getCurrentOdometer() + " km");
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, com.example.motocare.VehicleDetailsActivity.class);
            intent.putExtra("VEHICLE_ID", vehicle.getId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return vehicles.size();
    }

    public void setVehicles(List<Vehicle> vehicles) {
        this.vehicles = vehicles;
        notifyDataSetChanged();
    }

    class VehicleViewHolder extends RecyclerView.ViewHolder {
        private TextView tvVehicleName;
        private TextView tvVehicleRegNo;
        private TextView tvFuelBadge;
        private TextView tvOdoBadge;
        private ImageView ivVehicleIcon;

        public VehicleViewHolder(@NonNull View itemView) {
            super(itemView);
            tvVehicleName = itemView.findViewById(R.id.tvVehicleName);
            tvVehicleRegNo = itemView.findViewById(R.id.tvVehicleRegNo);
            tvFuelBadge = itemView.findViewById(R.id.tvFuelBadge);
            tvOdoBadge = itemView.findViewById(R.id.tvOdoBadge);
            ivVehicleIcon = itemView.findViewById(R.id.ivVehicleIcon);
        }
    }
}
