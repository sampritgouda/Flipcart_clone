package com.sam.flipcart.entities;

import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Entity
@Table(name="user")
public class User {

	

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	
	@NotBlank(message = "firstname is required")
	private String firstname;
	
	@NotBlank(message = "lastname is required")
	private String lastName;
	private String emailAdress;
	
	@Column(name = "is_available")
	private boolean isAvailable = true;  // default to available

	
	@NotBlank(message = "mobile number is required")
	@Column(name = "mobile_number", unique = true)
    @Pattern(regexp = "^\\d{10}$", message = "Enter a valid 10-digit mobile number")
	private String mobileNumber;
	
	private String gender;
	
    @Column(nullable = false)
    private String role; // USER, ADMIN, etc.

    @Column(nullable = false)
    private boolean enabled = true;
	
	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	public boolean isEnabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	@OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<Address> adresses;
	
	public User() {
		super();
		
	}
	public User(int id,
            @NotBlank(message = "firstname is required") String firstname,
            @NotBlank(message = "lastname is required") String lastName,
            String emailAdress,
            @NotBlank(message = "mobile number is required")
            @Pattern(regexp = "^\\d{10}$", message = "Enter a valid 10-digit mobile number") String mobileNumber,
            String gender,
            List<Address> adresses,
            String role,
            boolean enabled,
            boolean isAvailable) {
    super();
    this.id = id;
    this.firstname = firstname;
    this.lastName = lastName;
    this.emailAdress = emailAdress;
    this.mobileNumber = mobileNumber;
    this.gender = gender;
    this.adresses = adresses;
    this.role = role;
    this.enabled = enabled;
    this.isAvailable = isAvailable;
}



	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}
	public boolean isAvailable() {
	    return isAvailable;
	}

	public void setAvailable(boolean isAvailable) {
	    this.isAvailable = isAvailable;
	}


	public String getFirstname() {
		return firstname;
	}

	public void setFirstname(String firstname) {
		this.firstname = firstname;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public String getEmailAdress() {
		return emailAdress;
	}

	public void setEmailAdress(String emailAdress) {
		this.emailAdress = emailAdress;
	}

	public String getMobileNumber() {
		return mobileNumber;
	}

	public void setMobileNumber(String mobileNumber) {
		this.mobileNumber = mobileNumber;
	}

	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}

	public List<Address> getAdresses() {
		return adresses;
	}

	public void setAdresses(List<Address> adresses) {
		this.adresses = adresses;
	}

	@Override
	public String toString() {
		return "User [id=" + id + ", firstname=" + firstname + ", lastName=" + lastName + ", emailAdress=" + emailAdress
				+ ", mobileNumber=" + mobileNumber + ", gender=" + gender + ", adresses=" + adresses + "]";
	}

	
}
