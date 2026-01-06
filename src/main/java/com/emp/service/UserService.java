package com.emp.service;

import java.util.List;

import com.emp.dto.EmployeeRatingDTO;
import com.emp.model.User;

public interface UserService {
	void save(User user);
    User findByUsername(String username);
    boolean existsByUsername(String username);
    List<User> findByRole(String role);
    User findByUsernameWithTasks(String username);
     List<User> findAllEmployees();           // all employees
    List<User> findEmployeesLoggedInToday(); // today's active users
    
    List<EmployeeRatingDTO> getEmployeeRankings();

    Double calculateOverallRating(User user);

    User findById(Long id);


}
