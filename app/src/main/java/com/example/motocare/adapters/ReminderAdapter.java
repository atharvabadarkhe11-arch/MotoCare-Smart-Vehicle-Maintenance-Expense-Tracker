package com.example.motocare.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.motocare.R;
import com.example.motocare.entities.Reminder;
import com.example.motocare.repositories.ReminderRepository;

import java.util.ArrayList;
import java.util.List;

public class ReminderAdapter extends RecyclerView.Adapter<ReminderAdapter.ReminderViewHolder> {

    private List<Reminder> reminders = new ArrayList<>();
    private Context context;
    private ReminderRepository reminderRepository;

    public ReminderAdapter(Context context, ReminderRepository repository) {
        this.context = context;
        this.reminderRepository = repository;
    }

    @NonNull
    @Override
    public ReminderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_reminder, parent, false);
        return new ReminderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReminderViewHolder holder, int position) {
        Reminder reminder = reminders.get(position);

        holder.tvReminderType.setText(reminder.getReminderType());
        holder.tvReminderDate.setText("Due: " + reminder.getReminderDate());
        holder.tvReminderTitle.setText(reminder.getTitle());
        holder.tvReminderDesc.setText(reminder.getDescription() != null ? reminder.getDescription() : "");

        holder.cbCompleted.setOnCheckedChangeListener(null);
        holder.cbCompleted.setChecked(reminder.isCompleted());

        holder.cbCompleted.setOnCheckedChangeListener((buttonView, isChecked) -> {
            reminder.setCompleted(isChecked);
            reminderRepository.update(reminder);
        });
    }

    @Override
    public int getItemCount() {
        return reminders.size();
    }

    public void setReminders(List<Reminder> reminders) {
        this.reminders = reminders;
        notifyDataSetChanged();
    }

    class ReminderViewHolder extends RecyclerView.ViewHolder {
        private TextView tvReminderType, tvReminderDate, tvReminderTitle, tvReminderDesc;
        private CheckBox cbCompleted;

        public ReminderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvReminderType = itemView.findViewById(R.id.tvReminderType);
            tvReminderDate = itemView.findViewById(R.id.tvReminderDate);
            tvReminderTitle = itemView.findViewById(R.id.tvReminderTitle);
            tvReminderDesc = itemView.findViewById(R.id.tvReminderDesc);
            cbCompleted = itemView.findViewById(R.id.cbCompleted);
        }
    }
}
