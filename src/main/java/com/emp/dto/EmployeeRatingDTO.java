package com.emp.dto;

public class EmployeeRatingDTO {
    private Long id;
    private String username;
    private double averageRating;

    public EmployeeRatingDTO() {}

    public EmployeeRatingDTO(Long id, String username, double averageRating) {
        this.id = id;
        this.username = username;
        this.averageRating = averageRating;
    }

	public Long getId() {
		return id;
	}

	public String getUsername() {
		return username;
	}

	public double getAverageRating() {
		return averageRating;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public void setAverageRating(double averageRating) {
		this.averageRating = averageRating;
	}
    
}