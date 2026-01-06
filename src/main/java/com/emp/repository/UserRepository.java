package com.emp.repository;

import java.sql.Timestamp;
import java.time.LocalDateTime;
//import java.security.Timestamp;
import java.util.List;

import com.emp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Long> {
    User findByUsername(String username);
    List<User> findByRole(String role);         // this is needed for admin common dashboard

    
    // ✅ New method to fetch user + tasks eagerly
    @Query("SELECT u FROM User u LEFT JOIN FETCH u.tasks WHERE u.username = :username")
    User findByUsernameWithTasks(@Param("username") String username);

   
    List<User> findByRoleAndLastLoginBetween(String role, Timestamp start, Timestamp end);

    List<User> findByRoleIgnoreCase(String role);

    @Query("SELECT u FROM User u WHERE u.role = 'EMPLOYEE' AND u.lastLogin BETWEEN :start AND :end")
    List<User> findEmployeesLoggedInToday(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

}
