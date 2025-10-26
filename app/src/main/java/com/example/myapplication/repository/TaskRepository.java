package com.example.myapplication.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.myapplication.database.TaskDao;
import com.example.myapplication.database.TaskDatabase;
import com.example.myapplication.model.Task;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TaskRepository {
    
    private TaskDao taskDao;
    private LiveData<List<Task>> allTasks;
    private LiveData<List<Task>> activeTasks;
    private LiveData<List<Task>> completedTasks;
    private ExecutorService executorService;
    
    public TaskRepository(Application application) {
        TaskDatabase database = TaskDatabase.getInstance(application);
        taskDao = database.taskDao();
        allTasks = taskDao.getAllTasks();
        activeTasks = taskDao.getActiveTasks();
        completedTasks = taskDao.getCompletedTasks();
        executorService = Executors.newSingleThreadExecutor();
    }
    
    public void insert(Task task) {
        executorService.execute(() -> taskDao.insert(task));
    }
    
    public void update(Task task) {
        executorService.execute(() -> taskDao.update(task));
    }
    
    public void delete(Task task) {
        executorService.execute(() -> taskDao.delete(task));
    }
    
    public void deleteAllTasks() {
        executorService.execute(() -> taskDao.deleteAllTasks());
    }
    
    public LiveData<List<Task>> getAllTasks() {
        return allTasks;
    }
    
    public LiveData<List<Task>> getActiveTasks() {
        return activeTasks;
    }
    
    public LiveData<List<Task>> getCompletedTasks() {
        return completedTasks;
    }
    
    public LiveData<List<Task>> getTasksByCategory(String category) {
        return taskDao.getTasksByCategory(category);
    }
    
    public LiveData<List<Task>> getTasksByPriority(String priority) {
        return taskDao.getTasksByPriority(priority);
    }
}
