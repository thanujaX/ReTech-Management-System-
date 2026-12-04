package com.retech.model;

public class Customer {

    private int customerId;
    private String fullName;
    private String email;
    private String phone;
    private String address;

    public Customer() {}

    public Customer(int customerId, String fullName, String email, String phone, String address) {
        this.customerId = customerId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.address = address;
    }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }


    public String getDisplayId() {
        return String.format("CUS-%04d", customerId);
    }


    @Override
    public String toString() {
        return getDisplayId() + " - " + fullName;
    }
}