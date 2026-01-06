package com.emp.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.emp.dto.EmployeeRatingDTO;
import com.emp.model.Task;
import com.emp.model.TaskStatus;
import com.emp.model.User;
import com.emp.repository.TaskRepository;
import com.emp.repository.UserRepository;

@Service
public class TaskServiceImpl implements TaskService{
    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public void save(Task task) {
        taskRepository.save(task);
       
    }

    @Override
    public Task findById(Long id) {
        return taskRepository.findById(id).orElse(null);
    }

    @Override
    public List<Task> getTasksByUser(User user) {
        return taskRepository.findByAssignedTo(user);
    }

    @Override
    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    @Override
    public List<Task> findAll() {
        return taskRepository.findAll();
    }

    @Override
    public List<Task> findByAssignedToUsername(String username) {
        return taskRepository.findByAssignedToUsername(username);
    }

    @Override
    public void addRatingToEmployee(Task task) {
        User employee = task.getAssignedTo();
        if (employee != null && task.getRating() != null) {
            employee.addRating(task.getRating()); // updates ratingSum & count
            userRepository.save(employee); // persist updated user
        }
    }
    
    @Override
    public void saveTaskWithEmployee(Task task) {
        User employee = userRepository.findById(task.getAssignedTo().getId()).orElse(null);
        if (employee != null) {
            task.setAssignedTo(employee);
            taskRepository.save(task);
        }
    }

    @Override
    public Task getTaskById(Long id) {
        return taskRepository.findById(id).orElse(null);
    }

    @Override
    public List<EmployeeRatingDTO> getEmployeeRatingsSorted() {
        List<Object[]> results = taskRepository.findEmployeeAverageRatings();
        List<EmployeeRatingDTO> dtos = new ArrayList<>();

        for (Object[] obj : results) {
            Long empId = (Long) obj[0];
            Double avgRating = (Double) obj[1];
            User user = userRepository.findById(empId).orElse(null);
            if (user != null) {
                dtos.add(new EmployeeRatingDTO(user.getId(), user.getUsername(), avgRating));
            }
        }
        return dtos;
    }

    
    @Override
    public List<Task> findTasksByStatus(TaskStatus status) {
        return taskRepository.findByStatus(status);
    }

}
