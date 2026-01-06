package com.emp.service;


import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.emp.dto.EmployeeRatingDTO;
import com.emp.model.Task;
import com.emp.model.User;
import com.emp.repository.UserRepository;

@Service
public class UserServiceImpl implements UserService {
	 @Autowired
	    private UserRepository userRepo;

	    public void save(User user) {
	        userRepo.save(user);
	    }

	    public User findByUsername(String username) {
	        return userRepo.findByUsername(username);
	    }

	    public boolean existsByUsername(String username) {
	        return userRepo.findByUsername(username) != null;
	    }
	    public List<User> findByRole(String role) {
	        return userRepo.findByRole(role);
        }
	    @Override
	    public User findByUsernameWithTasks(String username) {
	        return userRepo.findByUsernameWithTasks(username);
	    }
	    
	    @Override
	    public List<User> findAllEmployees() {
	        return userRepo.findByRole("EMPLOYEE");
	    }

	    @Override
	    public List<User> findEmployeesLoggedInToday() {
	        LocalDate today = LocalDate.now();
	        LocalDateTime startOfDay = today.atStartOfDay();
	        LocalDateTime endOfDay = today.atTime(LocalTime.MAX);

	        return userRepo.findByRoleAndLastLoginBetween(
	            "EMPLOYEE",
	            Timestamp.valueOf(startOfDay),
	            Timestamp.valueOf(endOfDay)
	        );
	    }

	    @Override
	    public List<EmployeeRatingDTO> getEmployeeRankings() {
	        List<User> employees = userRepo.findByRole("EMPLOYEE");

	        return employees.stream()
	            .map(user -> {
	                List<Task> tasks = user.getTasks();
	                double averageRating = 0.0;

	                if (tasks != null && !tasks.isEmpty()) {
	                    double total = tasks.stream()
	                        .filter(task -> task.getRating() != null)
	                        .mapToDouble(Task::getRating)
	                        .sum();

	                    long count = tasks.stream()
	                        .filter(task -> task.getRating() != null)
	                        .count();

	                    if (count > 0) {
	                        averageRating = total / count;
	                    }
	                }

	                EmployeeRatingDTO dto = new EmployeeRatingDTO();
	                dto.setUsername(user.getUsername());
	                dto.setAverageRating(averageRating);
	                return dto;
	            })
	            .sorted((a, b) -> Double.compare(b.getAverageRating(), a.getAverageRating())) // Descending
	            .collect(Collectors.toList());
	    }

	   	    @Override
	    public Double calculateOverallRating(User user) {
	        List<Task> tasks = user.getTasks();
	        if (tasks == null || tasks.isEmpty()) {
	            return 0.0;
	        }

	        return tasks.stream()
	            .filter(task -> task.getRating() != null)
	            .mapToDouble(Task::getRating)
	            .sum();  // ✅ TOTAL rating, not average
	    }

	    @Override
	    public User findById(Long id) {
	        return userRepo.findById(id).orElse(null);
	    }

	    
}    /*@Override
public List<User> findEmployeesLoggedInToday() {
    LocalDate today = LocalDate.now();
    return userRepository.findAll().stream()
            .filter(u -> u.getLastLogin() != null &&
                         u.getLastLogin().toLocalDate().equals(today) &&
                         "EMPLOYEE".equalsIgnoreCase(u.getRole()))
            .collect(Collectors.toList());
}

	     */
	     
/* public Double calculateOverallRating(User user) {
	        List<Task> tasks = user.getTasks();
	        if (tasks == null || tasks.isEmpty()) {
	            return null;
	        }

	        double total = 0;
	        int count = 0;

	        for (Task task : tasks) {
	            if (task.getRating() != null) {
	                total += task.getRating();
	                count++;
	            }
	        }

	        return count > 0 ? total / count : null;
	    }

 */
