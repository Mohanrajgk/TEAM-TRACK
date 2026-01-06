package com.emp.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name="users")
public class User {
	 @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;

	    @Column(unique = true)
	    
	    @NotBlank(message = "Username is required")
	    private String username;
	    private String role;
	    
	    @Size(min = 6, message = "Password must be at least 6 characters")
		private String password;
	    
	    private int ratingSum = 0;
	    private int ratingCount = 0;

	    private Integer rating;            // final rating shown to admin/user

	    @Temporal(TemporalType.TIMESTAMP)
	    private Date lastLogin;

	    
	    @Transient
	    private Double overallRating;

	    public Double getOverallRating() {
	        return overallRating;
	    }

	    public void setOverallRating(Double overallRating) {
	        this.overallRating = overallRating;
	    }

	    	    
	  //  @OneToMany(mappedBy = "assignedTo")
	    //private List<Task> tasks = new ArrayList<>();
	    @OneToMany(mappedBy = "assignedTo", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	    private List<Task> tasks;

	    public void addRating(int rating) {
	        this.ratingSum += rating;
	        this.ratingCount++;
	        this.rating = (int) getAverageRating(); // Optional: update current rating
	    }

	    public double getAverageRating() {
	        return ratingCount == 0 ? 0 : (double) ratingSum / ratingCount;
	    }

	    
	    public List<Task> getTasks() {
	        return tasks;
	    }

	    public void setTasks(List<Task> tasks) {
	        this.tasks = tasks;
	    }

	    public Long getId() {
			return id;
		}
		public void setId(Long id) {
			this.id = id;
		}
		public String getUsername() {
			return username;
		}
		public void setUsername(String username) {
			this.username = username;
		}
		
		public String getRole() {
			return role;
		}
		public void setRole(String role) {
			this.role = role;
		}
		public String getPassword() {
			return password;
		}
		public void setPassword(String password) {
			this.password = password;
		}
		public Integer getRating() {
			return rating;
		}
		public void setRating(Integer rating) {
			this.rating = rating;
		}

		public int getRatingSum() {
			return ratingSum;
		}

		public int getRatingCount() {
			return ratingCount;
		}

		public Date getLastLogin() {
			return lastLogin;
		}

		public void setRatingSum(int ratingSum) {
			this.ratingSum = ratingSum;
		}

		public void setRatingCount(int ratingCount) {
			this.ratingCount = ratingCount;
		}

		public void setLastLogin(Date lastLogin) {
			this.lastLogin = lastLogin;
		}
		
}
