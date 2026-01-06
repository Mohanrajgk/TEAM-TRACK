package com.emp.controller;

//import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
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
//@RequestMapping("/admin")

public class AdminController {
	@Autowired     private UserService userService;

	 @Autowired 	    private TaskService taskService;

	    // Handle "View All Employees" button
	    @GetMapping("/admin/employees")
	    public String showAllEmployees(Model model) {
	        List<User> employees = userService.findByRole("EMPLOYEE");
	        model.addAttribute("employees", employees);
	        model.addAttribute("title", "All Employees(ID & Username Only)");
	        	    return "employees_only_view"; 
	    }

	    // Handle "Logged In Today" button
	    @GetMapping("/admin/logged-in-today")
	    public String showLoggedInTodayEmployees(Model model) {
	        List<User> employees = userService.findEmployeesLoggedInToday();
	        model.addAttribute("employees", employees);
	        model.addAttribute("title", "Employees Logged in Today");
	        return "admin_dashboard";
	    }
	

    
    @GetMapping("/admin/assign-task")           //to load assign task form
    public String showAssignTaskForm(Model model) {
        model.addAttribute("task", new Task());
        model.addAttribute("employees", userService.findByRole("EMPLOYEE"));
        return "assign_task";
    }

    @PostMapping("/admin/assign-task")          //to handle task submission
    public String assignTask(@ModelAttribute("task") Task task) {
       // taskService.save(task);
        taskService.saveTaskWithEmployee(task);
        return "redirect:/admin/dashboard";
    }
    
    
    
    @GetMapping("/admin/rankings")
    public String showEmployeeRankingDashboard(Model model) {
        List<EmployeeRatingDTO> rankings = taskService.getEmployeeRatingsSorted();
        model.addAttribute("rankings", rankings);
        return "ranking_dashboard";  
    }
    
    @GetMapping("/admin/dashboard")
    public String showAdminDashboard(Model model) {
        List<User> employees = userService.findAllEmployees();

        for (User emp : employees) {
            Double overallRating = userService.calculateOverallRating(emp);
            emp.setOverallRating(overallRating);
        }

        model.addAttribute("employees", employees);
        model.addAttribute("tasks", taskService.getAllTasks()); // Optional: include all tasks

        model.addAttribute("title", "Admin Dashboard");
        return "admin_dashboard";
    }

    @GetMapping("/admin/view-tasks/{userId}")
    public String viewTasksForEmployee(@PathVariable Long userId, Model model) {
        User user = userService.findById(userId);  // Add this method in UserService if not exists
        if (user == null) {
            model.addAttribute("error", "User not found");
            return "error"; // fallback page
        }

        List<Task> tasks = taskService.getTasksByUser(user);
        model.addAttribute("tasks", tasks);
        model.addAttribute("employee", user);
        return "employee_task_view"; // You'll create this HTML view
    }
    
    @GetMapping("/admin/approvals")
    public String showPendingApprovals(Model model) {
        List<Task> completedTasks = taskService.findTasksByStatus(TaskStatus.COMPLETED);
        model.addAttribute("completedTasks", completedTasks);
        return "tasks_approval";  // This refers to the HTML page we already created
    }

 
    @PostMapping("/admin/approve-task/{id}")
    public String approveTask(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Task task = taskService.findById(id);
        if (task != null && task.getStatus() == TaskStatus.COMPLETED) {
            task.setStatus(TaskStatus.APPROVED);
            taskService.save(task);
            redirectAttributes.addFlashAttribute("success", "Task approved successfully.");
        } else {
            redirectAttributes.addFlashAttribute("error", "Invalid task approval attempt.");
        }
        return "redirect:/admin/approvals";
    }

    @PostMapping("/admin/reject-task/{id}")
    public String rejectTask(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Task task = taskService.findById(id);
        if (task != null && task.getStatus() == TaskStatus.COMPLETED) {
            task.setStatus(TaskStatus.REJECTED);
            taskService.save(task);
            redirectAttributes.addFlashAttribute("success", "Task rejected successfully.");
        } else {
            redirectAttributes.addFlashAttribute("error", "Invalid task rejection attempt.");
        }
        return "redirect:/admin/approvals";
    }

    
    @PostMapping("/admin/rate-task")
    public String rateTask(@RequestParam Long taskId,
                           @RequestParam Integer rating,
                           RedirectAttributes redirectAttributes) {
        Task task = taskService.findById(taskId);
        if (task != null && task.getStatus() == TaskStatus.APPROVED) {
            task.setRating(rating);
            taskService.save(task);
            redirectAttributes.addFlashAttribute("success", "Task rated successfully.");
        } else {
            redirectAttributes.addFlashAttribute("error", "Only approved tasks can be rated.");
        }
        return "redirect:/admin/dashboard";
    }

}

/*@PostMapping("/admin/rate-task")
    public String rateTask(@RequestParam Long taskId,
                           @RequestParam Integer rating,
                           RedirectAttributes redirectAttributes) {
        Task task = taskService.findById(taskId);
        if (task != null && task.getStatus() == TaskStatus.COMPLETED) {
            task.setRating(rating);
            taskService.save(task);
            redirectAttributes.addFlashAttribute("success", "Task rated successfully.");
        } else {
            redirectAttributes.addFlashAttribute("error", "Cannot rate task unless it is completed.");
        }
        return "redirect:/admin/dashboard";
    }

 */
  /*  @GetMapping("/admin/rankings")
    public String viewRankingsForAdmin(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            return "redirect:/login";
        }

        List<EmployeeRatingDTO> rankings = userService.getEmployeeRankings();
        model.addAttribute("rankings", rankings);
        model.addAttribute("user", user);

        return "ranking_dashboard";
    }*/


	/*@GetMapping("/admin/dashboard")             // to load dashboard & Show admin dashboard with all employees by default

	public String adminDashboard(Model model) {
	    List<User> employees = userService.findByRole("EMPLOYEE");
       List<Task> tasks = taskService.getAllTasks(); // Get all tasks for all employees

	    model.addAttribute("employees", employees);
       model.addAttribute("tasks", tasks); // Pass tasks to the view
      // model.addAttribute("title", "All Employees");
       model.addAttribute("title", "Admin Dashboard");

	    return "admin_dashboard";
	}	 */  



/*  @GetMapping("/admin/tasks/edit/{id}")
public String showEditForm(@PathVariable Long id, Model model) {
    Task task = taskService.findById(id);
    model.addAttribute("task", task);
    return "edit_task";
}

@PostMapping("/admin/tasks/update")
public String updateTask(@ModelAttribute Task task) {
    taskService.save(task);
    return "redirect:/admin/dashboard";
}*/