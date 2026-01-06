package com.emp.service;

import java.util.List;

import com.emp.dto.EmployeeRatingDTO;
import com.emp.model.Task;
import com.emp.model.TaskStatus;
import com.emp.model.User;

public interface TaskService {
	void save(Task task);
    List<Task> getTasksByUser(User user);
    Task findById(Long id);
    Task getTaskById(Long id); 
    List<Task> getAllTasks();
    List<Task> findAll();
    List<Task> findByAssignedToUsername(String username);
    void addRatingToEmployee(Task task);  // updates employee rating
    void saveTaskWithEmployee(Task task); // ✅ new method
    List<EmployeeRatingDTO> getEmployeeRatingsSorted() ;
    
    List<Task> findTasksByStatus(TaskStatus status);

}
