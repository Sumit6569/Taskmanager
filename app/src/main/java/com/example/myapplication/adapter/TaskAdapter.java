package com.example.myapplication.adapter;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.model.Task;
import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class TaskAdapter extends ListAdapter<Task, TaskAdapter.TaskHolder> {
    
    private OnItemClickListener listener;
    
    public TaskAdapter() {
        super(DIFF_CALLBACK);
    }
    
    private static final DiffUtil.ItemCallback<Task> DIFF_CALLBACK = new DiffUtil.ItemCallback<Task>() {
        @Override
        public boolean areItemsTheSame(@NonNull Task oldItem, @NonNull Task newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Task oldItem, @NonNull Task newItem) {
            return oldItem.getTitle().equals(newItem.getTitle()) &&
                    oldItem.getDescription().equals(newItem.getDescription()) &&
                    oldItem.isCompleted() == newItem.isCompleted() &&
                    oldItem.getPriority().equals(newItem.getPriority());
        }
    };
    
    @NonNull
    @Override
    public TaskHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.task_item, parent, false);
        return new TaskHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskHolder holder, int position) {
        Task currentTask = getItem(position);
        holder.textViewTitle.setText(currentTask.getTitle());
        holder.textViewDescription.setText(currentTask.getDescription());
        holder.textViewCategory.setText(currentTask.getCategory().toUpperCase());
        holder.textViewPriority.setText(currentTask.getPriority());
        
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd", Locale.getDefault());
        holder.textViewDueDate.setText(sdf.format(new Date(currentTask.getDueDate())));
        
        holder.checkBoxCompleted.setChecked(currentTask.isCompleted());
        
        // Set priority indicator and badge color
        int priorityColor;
        switch (currentTask.getPriority()) {
            case "HIGH":
                priorityColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.priority_high);
                break;
            case "MEDIUM":
                priorityColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.priority_medium);
                break;
            case "LOW":
                priorityColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.priority_low);
                break;
            default:
                priorityColor = Color.GRAY;
        }
        
        // Set priority indicator bar at top
        holder.priorityIndicator.setBackgroundColor(priorityColor);
        
        // Set priority badge background
        GradientDrawable priorityBadge = new GradientDrawable();
        priorityBadge.setColor(priorityColor);
        priorityBadge.setCornerRadius(16 * holder.itemView.getContext().getResources().getDisplayMetrics().density);
        holder.textViewPriority.setBackground(priorityBadge);
        
        // Set category badge color based on category
        int categoryColor;
        String category = currentTask.getCategory().toLowerCase();
        if (category.contains("work")) {
            categoryColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.category_work);
        } else if (category.contains("personal")) {
            categoryColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.category_personal);
        } else if (category.contains("shopping")) {
            categoryColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.category_shopping);
        } else if (category.contains("health")) {
            categoryColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.category_health);
        } else {
            categoryColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.category_general);
        }
        
        GradientDrawable categoryBadge = new GradientDrawable();
        categoryBadge.setColor(categoryColor);
        categoryBadge.setCornerRadius(16 * holder.itemView.getContext().getResources().getDisplayMetrics().density);
        holder.textViewCategory.setBackground(categoryBadge);
        
        // Apply strikethrough if completed
        if (currentTask.isCompleted()) {
            holder.textViewTitle.setPaintFlags(holder.textViewTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.cardView.setAlpha(0.7f);
        } else {
            holder.textViewTitle.setPaintFlags(holder.textViewTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.cardView.setAlpha(1.0f);
        }
    }

    public Task getTaskAt(int position) {
        return getItem(position);
    }
    
    class TaskHolder extends RecyclerView.ViewHolder {
        private MaterialCardView cardView;
        private View priorityIndicator;
        private TextView textViewTitle;
        private TextView textViewDescription;
        private TextView textViewCategory;
        private TextView textViewPriority;
        private TextView textViewDueDate;
        private CheckBox checkBoxCompleted;
        private ImageButton buttonDelete;
        
        public TaskHolder(@NonNull View itemView) {
            super(itemView);
            cardView = itemView.findViewById(R.id.card_view);
            priorityIndicator = itemView.findViewById(R.id.priority_indicator);
            textViewTitle = itemView.findViewById(R.id.text_view_title);
            textViewDescription = itemView.findViewById(R.id.text_view_description);
            textViewCategory = itemView.findViewById(R.id.text_view_category);
            textViewPriority = itemView.findViewById(R.id.text_view_priority);
            textViewDueDate = itemView.findViewById(R.id.text_view_due_date);
            checkBoxCompleted = itemView.findViewById(R.id.check_box_completed);
            buttonDelete = itemView.findViewById(R.id.button_delete);
            
            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (listener != null && position != RecyclerView.NO_POSITION) {
                    listener.onItemClick(getItem(position));
                }
            });
            
            checkBoxCompleted.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (listener != null && position != RecyclerView.NO_POSITION) {
                    listener.onCheckBoxClick(getItem(position), checkBoxCompleted.isChecked());
                }
            });
            
            buttonDelete.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (listener != null && position != RecyclerView.NO_POSITION) {
                    listener.onDeleteClick(getItem(position));
                }
            });
        }
    }
    
    public interface OnItemClickListener {
        void onItemClick(Task task);
        void onCheckBoxClick(Task task, boolean isChecked);
        void onDeleteClick(Task task);
    }
    
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }
}
