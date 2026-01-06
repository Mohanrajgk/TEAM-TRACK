package com.emp.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.emp.model.Task;
import com.emp.model.TaskStatus;
import com.emp.model.User;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByAssignedToUsername(String username);      // optional
    List<Task> findByAssignedTo(User user);       // preferred when you have the User object

    @Query("SELECT t.assignedTo.id AS employeeId, AVG(t.rating) AS avgRating " +
    	       "FROM Task t WHERE t.rating IS NOT NULL GROUP BY t.assignedTo.id ORDER BY avgRating DESC")
    	List<Object[]> findEmployeeAverageRatings();

    	List<Task> findByStatus(TaskStatus status);

}
