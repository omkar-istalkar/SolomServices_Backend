package com.example.demo.dto;

import com.example.demo.enums.RegistrationType;

public class RegisterUserRequest 
{
	private String email;
	private String fullName;
	private String address;
	private String mobileNumber;
	private RegistrationType regType;
	private String orgName;
	private String orgAddress;
	private String orgPhoneNumber;
	private String password;
	
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getFullName() {
		return fullName;
	}
	public void setFullName(String fullName) {
		this.fullName = fullName;
	}
	public String getAddress() {
		return address;
	}
	public void setAddress(String address) {
		this.address = address;
	}
	public String getMobileNumber() {
		return mobileNumber;
	}
	public void setMobileNumber(String mobileNumber) {
		this.mobileNumber = mobileNumber;
	}
	public RegistrationType getRegType() {
		return regType;
	}
	public void setRegType(RegistrationType regType) {
		this.regType = regType;
	}
	
	public String getOrgName() {
		return orgName;
	}
	public void setOrgName(String orgName) {
		this.orgName = orgName;
	}
	

	public String getOrgAddress() {
		return orgAddress;
	}
	public void setOrgAddress(String orgAddress) {
		this.orgAddress = orgAddress;
	}
	public String getOrgPhoneNumber() {
		return orgPhoneNumber;
	}
	public void setOrgPhoneNumber(String orgPhoneNumber) {
		this.orgPhoneNumber = orgPhoneNumber;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
}