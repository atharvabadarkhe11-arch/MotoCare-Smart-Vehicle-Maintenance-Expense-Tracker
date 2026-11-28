package com.example.motocare.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.motocare.R;
import com.example.motocare.entities.MaintenanceSchedule;
import com.example.motocare.repositories.MaintenanceScheduleRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MaintenanceAdapter extends RecyclerView.Adapter<MaintenanceAdapter.MaintenanceViewHolder> {

    private List<MaintenanceSchedule> schedules = new ArrayList<>();
    private MaintenanceScheduleRepository repository;

    public MaintenanceAdapter(MaintenanceScheduleRepository repository) {
        this.repository = repository;
    }

    @NonNull
    @Override
    public MaintenanceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_maintenance_schedule, parent, false);
        return new MaintenanceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MaintenanceViewHolder holder, int position) {
        MaintenanceSchedule schedule = schedules.get(position);
        holder.tvTaskName.setText(schedule.getTaskName());

        String dueOdoText = (schedule.getDueOdometer() > 0) ? String.format(Locale.getDefault(), "%d km", schedule.getDueOdometer()) : "N/A";
        String dueDateText = (schedule.getDueDate() != null && !schedule.getDueDate().isEmpty()) ? schedule.getDueDate() : "N/A";
        holder.tvDueInfo.setText("Due: " + dueOdoText + " | " + dueDateText);

        holder.cbCompleted.setOnCheckedChangeListener(null);
        holder.cbCompleted.setChecked(schedule.isCompleted());
        holder.cbCompleted.setOnCheckedChangeListener((buttonView, isChecked) -> {
            schedule.setCompleted(isChecked);
            repository.update(schedule);
        });
    }

    @Override
    public int getItemCount() {
        return schedules.size();
    }

    public void setSchedules(List<MaintenanceSchedule> schedules) {
        this.schedules = schedules;
        notifyDataSetChanged();
    }

    class MaintenanceViewHolder extends RecyclerView.ViewHolder {
        private TextView tvTaskName, tvDueInfo;
        private CheckBox cbCompleted;

        public MaintenanceViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTaskName = itemView.findViewById(R.id.tvTaskName);
            tvDueInfo = itemView.findViewById(R.id.tvDueInfo);
            cbCompleted = itemView.findViewById(R.id.cbCompleted);
        }
    }
}
