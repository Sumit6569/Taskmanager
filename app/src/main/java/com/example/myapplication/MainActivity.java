package com.example.myapplication;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.adapter.TaskAdapter;
import com.example.myapplication.model.Task;
import com.example.myapplication.viewmodel.TaskViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    
    private TaskViewModel taskViewModel;
    private TaskAdapter adapter;
    private EditText searchEditText;
    private TextView textTotalTasks;
    private TextView textCompletedTasks;
    private TextView textPendingTasks;
    private LinearLayout emptyState;
    
    private String filterMode = "ALL";
    private List<Task> allTasksList = new ArrayList<>();
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        // Setup toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        
        FloatingActionButton buttonAddTask = findViewById(R.id.button_add_task);
        RecyclerView recyclerView = findViewById(R.id.recycler_view);
        searchEditText = findViewById(R.id.search_edit_text);
        textTotalTasks = findViewById(R.id.text_total_tasks);
        textCompletedTasks = findViewById(R.id.text_completed_tasks);
        textPendingTasks = findViewById(R.id.text_pending_tasks);
        emptyState = findViewById(R.id.empty_state);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);
        
        adapter = new TaskAdapter();
        recyclerView.setAdapter(adapter);
        
        taskViewModel = new ViewModelProvider(this).get(TaskViewModel.class);
        taskViewModel.getAllTasks().observe(this, tasks -> {
            allTasksList = tasks;
            updateTaskList();
            updateStatistics(tasks);
            updateEmptyState(tasks);
        });
        
        // Search functionality
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterTasks(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
        
        buttonAddTask.setOnClickListener(v -> showAddTaskDialog());
        
        // Swipe to delete
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0,
                ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView,
                                  @NonNull RecyclerView.ViewHolder viewHolder,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                Task task = adapter.getTaskAt(viewHolder.getAdapterPosition());
                taskViewModel.delete(task);
                Toast.makeText(MainActivity.this, "Task deleted", Toast.LENGTH_SHORT).show();
            }
        }).attachToRecyclerView(recyclerView);
        
        adapter.setOnItemClickListener(new TaskAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Task task) {
                showEditTaskDialog(task);
            }

            @Override
            public void onCheckBoxClick(Task task, boolean isChecked) {
                task.setCompleted(isChecked);
                taskViewModel.update(task);
            }

            @Override
            public void onDeleteClick(Task task) {
                taskViewModel.delete(task);
                Toast.makeText(MainActivity.this, "Task deleted", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void updateEmptyState(List<Task> tasks) {
        if (tasks == null || tasks.isEmpty()) {
            emptyState.setVisibility(View.VISIBLE);
        } else {
            emptyState.setVisibility(View.GONE);
        }
    }
    
    private void updateStatistics(List<Task> tasks) {
        if (tasks == null) return;
        
        int total = tasks.size();
        int completed = 0;
        int pending = 0;
        
        for (Task task : tasks) {
            if (task.isCompleted()) {
                completed++;
            } else {
                pending++;
            }
        }
        
        textTotalTasks.setText(String.valueOf(total));
        textCompletedTasks.setText(String.valueOf(completed));
        textPendingTasks.setText(String.valueOf(pending));
    }
    
    private void filterTasks(String query) {
        if (query.isEmpty()) {
            updateTaskList();
            return;
        }
        
        List<Task> filteredList = new ArrayList<>();
        for (Task task : allTasksList) {
            if (task.getTitle().toLowerCase().contains(query.toLowerCase()) ||
                task.getDescription().toLowerCase().contains(query.toLowerCase()) ||
                task.getCategory().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(task);
            }
        }
        adapter.submitList(filteredList);
    }
    
    private void updateTaskList() {
        switch (filterMode) {
            case "ACTIVE":
                taskViewModel.getActiveTasks().observe(this, tasks -> adapter.submitList(tasks));
                break;
            case "COMPLETED":
                taskViewModel.getCompletedTasks().observe(this, tasks -> adapter.submitList(tasks));
                break;
            case "HIGH":
            case "MEDIUM":
            case "LOW":
                taskViewModel.getTasksByPriority(filterMode).observe(this, tasks -> adapter.submitList(tasks));
                break;
            default:
                taskViewModel.getAllTasks().observe(this, tasks -> adapter.submitList(tasks));
        }
    }
    
    private void showAddTaskDialog() {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_edit_task, null);
        dialogBuilder.setView(dialogView);
        
        EditText editTextTitle = dialogView.findViewById(R.id.edit_text_title);
        EditText editTextDescription = dialogView.findViewById(R.id.edit_text_description);
        EditText editTextCategory = dialogView.findViewById(R.id.edit_text_category);
        Spinner spinnerPriority = dialogView.findViewById(R.id.spinner_priority);
        Button buttonSelectDate = dialogView.findViewById(R.id.button_select_date);
        
        ArrayAdapter<CharSequence> priorityAdapter = ArrayAdapter.createFromResource(this,
                R.array.priority_array, android.R.layout.simple_spinner_item);
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPriority.setAdapter(priorityAdapter);
        
        final long[] selectedDate = {System.currentTimeMillis()};
        
        buttonSelectDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                    (view, year, month, dayOfMonth) -> {
                        calendar.set(year, month, dayOfMonth);
                        selectedDate[0] = calendar.getTimeInMillis();
                        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
                        buttonSelectDate.setText(sdf.format(calendar.getTime()));
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH));
            datePickerDialog.show();
        });
        
        dialogBuilder.setTitle("Add New Task");
        dialogBuilder.setPositiveButton("Add", (dialog, which) -> {
            String title = editTextTitle.getText().toString().trim();
            String description = editTextDescription.getText().toString().trim();
            String category = editTextCategory.getText().toString().trim();
            String priority = spinnerPriority.getSelectedItem().toString();
            
            if (title.isEmpty()) {
                Toast.makeText(this, "Please enter a title", Toast.LENGTH_SHORT).show();
                return;
            }
            
            if (category.isEmpty()) {
                category = "General";
            }
            
            Task task = new Task(title, description, category, priority, selectedDate[0]);
            taskViewModel.insert(task);
            Toast.makeText(this, "Task added", Toast.LENGTH_SHORT).show();
        });
        
        dialogBuilder.setNegativeButton("Cancel", null);
        dialogBuilder.create().show();
    }
    
    private void showEditTaskDialog(Task task) {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_edit_task, null);
        dialogBuilder.setView(dialogView);
        
        EditText editTextTitle = dialogView.findViewById(R.id.edit_text_title);
        EditText editTextDescription = dialogView.findViewById(R.id.edit_text_description);
        EditText editTextCategory = dialogView.findViewById(R.id.edit_text_category);
        Spinner spinnerPriority = dialogView.findViewById(R.id.spinner_priority);
        Button buttonSelectDate = dialogView.findViewById(R.id.button_select_date);
        
        editTextTitle.setText(task.getTitle());
        editTextDescription.setText(task.getDescription());
        editTextCategory.setText(task.getCategory());
        
        ArrayAdapter<CharSequence> priorityAdapter = ArrayAdapter.createFromResource(this,
                R.array.priority_array, android.R.layout.simple_spinner_item);
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPriority.setAdapter(priorityAdapter);
        
        int priorityPosition = priorityAdapter.getPosition(task.getPriority());
        spinnerPriority.setSelection(priorityPosition);
        
        final long[] selectedDate = {task.getDueDate()};
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        buttonSelectDate.setText(sdf.format(task.getDueDate()));
        
        buttonSelectDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            calendar.setTimeInMillis(selectedDate[0]);
            DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                    (view, year, month, dayOfMonth) -> {
                        calendar.set(year, month, dayOfMonth);
                        selectedDate[0] = calendar.getTimeInMillis();
                        buttonSelectDate.setText(sdf.format(calendar.getTime()));
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH));
            datePickerDialog.show();
        });
        
        dialogBuilder.setTitle("Edit Task");
        dialogBuilder.setPositiveButton("Update", (dialog, which) -> {
            String title = editTextTitle.getText().toString().trim();
            String description = editTextDescription.getText().toString().trim();
            String category = editTextCategory.getText().toString().trim();
            String priority = spinnerPriority.getSelectedItem().toString();
            
            if (title.isEmpty()) {
                Toast.makeText(this, "Please enter a title", Toast.LENGTH_SHORT).show();
                return;
            }
            
            if (category.isEmpty()) {
                category = "General";
            }
            
            task.setTitle(title);
            task.setDescription(description);
            task.setCategory(category);
            task.setPriority(priority);
            task.setDueDate(selectedDate[0]);
            
            taskViewModel.update(task);
            Toast.makeText(this, "Task updated", Toast.LENGTH_SHORT).show();
        });
        
        dialogBuilder.setNegativeButton("Cancel", null);
        dialogBuilder.create().show();
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        
        if (id == R.id.delete_all_tasks) {
            new AlertDialog.Builder(this)
                    .setTitle("Delete All Tasks")
                    .setMessage("Are you sure you want to delete all tasks?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        taskViewModel.deleteAllTasks();
                        Toast.makeText(this, "All tasks deleted", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("No", null)
                    .show();
            return true;
        } else if (id == R.id.filter_all) {
            filterMode = "ALL";
            updateTaskList();
            return true;
        } else if (id == R.id.filter_active) {
            filterMode = "ACTIVE";
            updateTaskList();
            return true;
        } else if (id == R.id.filter_completed) {
            filterMode = "COMPLETED";
            updateTaskList();
            return true;
        } else if (id == R.id.filter_high) {
            filterMode = "HIGH";
            updateTaskList();
            return true;
        } else if (id == R.id.filter_medium) {
            filterMode = "MEDIUM";
            updateTaskList();
            return true;
        } else if (id == R.id.filter_low) {
            filterMode = "LOW";
            updateTaskList();
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }
}
