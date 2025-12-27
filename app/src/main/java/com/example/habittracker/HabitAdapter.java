package com.example.habittracker;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class HabitAdapter extends RecyclerView.Adapter<HabitAdapter.HabitViewHolder> {

    private List<HabitWithProgress> habitsWithProgress;
    private Context context;

    public interface OnItemClickListener {
        void onItemClick(HabitWithProgress habitWithProgress);
    }

    private OnItemClickListener listener;

    public HabitAdapter(Context context, List<HabitWithProgress> habitsWithProgress, OnItemClickListener listener) {
        this.context = context;
        this.habitsWithProgress = habitsWithProgress;
        this.listener = listener;
    }

    @NonNull
    @Override
    public HabitViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_habit, parent, false);
        return new HabitViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HabitViewHolder holder, int position) {
        HabitWithProgress habitWithProgress = habitsWithProgress.get(position);
        Habit habit = habitWithProgress.getHabit();

        holder.textViewTitle.setText(habit.getTitle());
        holder.textViewTarget.setText("Цель: " + habit.getTarget() + " раз в " + getPeriodDisplayText(habit.getPeriod()));
        holder.textViewProgress.setText("Выполнено: " + habitWithProgress.getCompletedCount() + "/" + habit.getTarget());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(habitWithProgress);
            }
        });
    }

    private String getPeriodDisplayText(String period) {
        switch (period) {
            case "daily":
                return "день";
            case "weekly":
                return "неделю";
            case "monthly":
                return "месяц";
            default:
                return "период";
        }
    }

    @Override
    public int getItemCount() {
        return habitsWithProgress.size();
    }

    public static class HabitViewHolder extends RecyclerView.ViewHolder {
        TextView textViewTitle;
        TextView textViewTarget;
        TextView textViewProgress;
        CardView cardView;

        public HabitViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewTitle = itemView.findViewById(R.id.textViewTitle);
            textViewTarget = itemView.findViewById(R.id.textViewTarget);
            textViewProgress = itemView.findViewById(R.id.textViewProgress);
            cardView = itemView.findViewById(R.id.cardView);
        }
    }
}