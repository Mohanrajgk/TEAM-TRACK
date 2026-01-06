package com.emp.controller;

//import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.emp.dto.EmployeeRatingDTO;
import com.emp.model.Task;
import com.emp.model.TaskStatus;
import com.emp.model.User;
import com.emp.service.TaskService;
import com.emp.service.UserService;

import jakarta.servlet.http.HttpSession;


@Controller
public class EmployeeController {
	@Autowired     private UserService userService;
	
	//@Transactional  // ✅ This keeps the session open to fetch lazy collections
 
	@Autowired     private TaskService taskService;

  
	@GetMapping("/employee/dashboard")
	public String employeeDashboard(HttpSession session, Model model) {
	    User loggedInUser = (User) session.getAttribute("loggedInUser");
	    
        // 🔍 Debug log to verify if user is correctly retrieved from session
        if (loggedInUser != null) {
            System.out.println("Employee Dashboard Accessed by: " + loggedInUser.getUsername());
        } 
	    if (loggedInUser == null) {
            System.out.println("No user found in session. Redirecting to login.");
            return "redirect:/login";        //safety check
        }

	    if (loggedInUser.getTasks() != null) {
	       // model.addAttribute("tasks", loggedInUser.getTasks());
	    	
	        List<Task> tasks = taskService.getTasksByUser(loggedInUser);
	        model.addAttribute("tasks", tasks);

	    } else {
	        model.addAttribute("tasks", List.of()); // empty list to prevent Thymeleaf error
	    }
	    
	    model.addAttribute("user", loggedInUser);
	    return "employee_dashboard";
	}
	
	
	@PostMapping("/employee/update-status")
	public String updateTaskStatus(@RequestParam("taskId") Long taskId,
	                               @RequestParam("status") String status,
	                               RedirectAttributes redirectAttributes) {
	    try {
	        Task task = taskService.getTaskById(taskId);  // Make sure this returns a valid object
	        task.setStatus(TaskStatus.valueOf(status));   // Avoid valueOf() crash with invalid input
	        taskService.save(task);

	        redirectAttributes.addFlashAttribute("success", "Task status updated!");
	    } catch (Exception e) {
	        redirectAttributes.addFlashAttribute("error", "Error updating task: " + e.getMessage());
	    }

	    return "redirect:/employee/dashboard";
	}

	@GetMapping("/employee/rankings")
	public String showEmployeeRankingsForEmployee(Model model) {
	    List<EmployeeRatingDTO> rankings = userService.getEmployeeRankings();
	    model.addAttribute("rankings", rankings);
	    return "ranking_dashboard"; // ✅ same view, shared between admin & employee
	}
	/*@GetMapping("/employee/rankings")
	public String viewRankingsForEmployee(Model model, HttpSession session) {
	    User user = (User) session.getAttribute("user"); // ⚠️ Fetch logged-in user manually
	    if (user == null) {
	        return "redirect:/login"; // Or show error message
	    }

	    List<EmployeeRatingDTO> rankings = userService.getEmployeeRankings();
	    model.addAttribute("rankings", rankings);
	    model.addAttribute("user", user); // ⚠️ Needed in HTML for role-based button

	    return "ranking_dashboard";
	}
*/

}
	



/*
	// ✅ Handle Task Status Update
    @PostMapping("/employee/update-status")
    public String updateTaskStatus(@RequestParam Long taskId,
                                   @RequestParam String status,
                                   HttpSession session, RedirectAttributes redirectAttributes) {
        User loggedInUser = (User) session.getAttribute("loggedInUser");

        if (loggedInUser == null) {
            return "redirect:/login";
        }

        Task task = taskService.findById(taskId);
        if (task != null && task.getAssignedTo().getId().equals(loggedInUser.getId())) {
           try {
        	task.setStatus(TaskStatus.valueOf(status)); // <-- Convert string to Enum
            taskService.save(task); // <-- Save updated status
            redirectAttributes.addFlashAttribute("success", "✅ Task status updated successfully.");
            System.out.println("Received task status update: Task ID = " + taskId + ", Status = " + status);

        }catch (IllegalArgumentException e) {
            //System.out.println("Invalid status received: " + status);
            redirectAttributes.addFlashAttribute("error", "⚠️ Invalid status received.");

        }
      }
        return "redirect:/employee/dashboard";
    }
*/
   


