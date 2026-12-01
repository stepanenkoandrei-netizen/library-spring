package com.example.lab5_server;

import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;

@Repository
public class TaskRepository {
    private List<Task> taskList = new ArrayList<>();

    public List<Task> getAllTasks() { return taskList; }
    public void addTask(Task task) { taskList.add(task); }
    public void deleteTask(Long id) { taskList.removeIf(task -> task.getId().equals(id)); }
}