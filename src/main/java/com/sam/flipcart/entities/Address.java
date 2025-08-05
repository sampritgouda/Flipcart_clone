package com.sam.flipcart.entities;


import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Entity
@Table(name="address")
public class Address {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id;
	
	@NotBlank(message="Name is required ")
	private String name;
	
	@NotBlank(message="Mobile Number is required")
	private String mobileNumber;
	
	public String getMobileNumber() {
		return mobileNumber;
	}


	public void setMobileNumber(String mobileNumber) {
		this.mobileNumber = mobileNumber;
	}


	public String getName() {
		return name;
	}


	public void setName(String name) {
		this.name = name;
	}

	@NotBlank(message="state is required")
	private String state;

	public String getState() {
		return state;
	}


	public void setState(String state) {
		this.state = state;
	}

	private int pincode;
	
	@NotBlank(message = "locality is requierd")
	private String locality;
	
	@Size(min=10,max = 40)
	@NotBlank(message = "addressLine is requierd")
	
	
	private String addressLine;
	
	private String city;
	
	private String landmark;

	private String optionalMobileNumber;
	
	
	
	@ManyToOne
	@JoinColumn(name = "user_id")
	private User user;
	
	
	public Address() {
		super();
	
	}


	public int getId() {
		return id;
	}


	public void setId(int id) {
		this.id = id;
	}


	public int getPincode() {
		return pincode;
	}


	public void setPincode(int pincode) {
		this.pincode = pincode;
	}



	public String getLocality() {
		return locality;
	}


	public void setLocality(String locality) {
		this.locality = locality;
	}


	public String getAddressLine() {
		return addressLine;
	}


	public void setAddressLine(String addressLine) {
		this.addressLine = addressLine;
	}


	public String getCity() {
		return city;
	}


	public void setCity(String city) {
		this.city = city;
	}


	public String getLandmark() {
		return landmark;
	}


	public void setLandmark(String landmark) {
		this.landmark = landmark;
	}


	public String getOptionalMobileNumber() {
		return optionalMobileNumber;
	}


	public void setOptionalMobileNumber(String optionalMobileNumber) {
		this.optionalMobileNumber = optionalMobileNumber;
	}





	public User getUser() {
		return user;
	}


	public void setUser(User user) {
		this.user = user;
	}


	public Address(int id, @NotBlank(message = "Name is required ") String name,
			@NotBlank(message = "Mobile Number is required") String mobileNumber,
			@NotBlank(message = "state is required") String state, int pincode,
			@NotBlank(message = "locality is requierd") String locality,
			@Size(min = 10, max = 40) @NotBlank(message = "addressLine is requierd") String addressLine, String city,
			String landmark, String optionalMobileNumber, User user) {
		super();
		this.id = id;
		this.name = name;
		this.mobileNumber = mobileNumber;
		this.state = state;
		this.pincode = pincode;
		this.locality = locality;
		this.addressLine = addressLine;
		this.city = city;
		this.landmark = landmark;
		this.optionalMobileNumber = optionalMobileNumber;
		this.user = user;
	}


	@Override
	public String toString() {
		return "Address [id=" + id + ", name=" + name + ", mobileNumber=" + mobileNumber + ", state=" + state
				+ ", pincode=" + pincode + ", locality=" + locality + ", addressLine=" + addressLine + ", city=" + city
				+ ", landmark=" + landmark + ", optionalMobileNumber=" + optionalMobileNumber + ", user=" + user + "]";
	}




	
}
