package com.retech.service;

import com.retech.dao.CustomerDAO;
import com.retech.exception.ValidationException;
import com.retech.model.Customer;

import java.sql.SQLException;
import java.util.List;
import java.util.regex.Pattern;


public class CustomerService {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    //numbers
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^(?:\\+94|0)\\d{9}$");

    private final CustomerDAO customerDAO = new CustomerDAO();


    public List<Customer> getAllCustomers() throws SQLException {
        return customerDAO.findAll();
    }


    public Customer addCustomer(Customer customer) throws ValidationException, SQLException {

        validate(customer);

        customerDAO.insert(customer);

        return customer;
    }


    public void updateCustomer(Customer customer) throws ValidationException, SQLException {

        validate(customer);

        if (!customerDAO.update(customer)) {
            throw new ValidationException("This customer no longer exists.");
        }
    }


    public void deleteCustomer(Customer customer) throws ValidationException, SQLException {

        // Business rule (customers linked to repair history cannot be deleted)
        if (customerDAO.hasRepairs(customer.getCustomerId())) {
            throw new ValidationException(
                    customer.getDisplayId() + " has repair history and cannot be deleted.");
        }

        customerDAO.delete(customer.getCustomerId());
    }

    // VALIDATION


    private void validate(Customer customer) throws ValidationException, SQLException {

        String name = clean(customer.getFullName());

        String email = clean(customer.getEmail());

        String phone = clean(customer.getPhone()).replaceAll("[\\s-]", "");

        String address = clean(customer.getAddress());


        if (name.isEmpty()) {
            throw new ValidationException("Full name is required.");
        }

        if (name.length() < 2 || name.length() > 100) {
            throw new ValidationException("Full name must be 2 to 100 characters.");
        }

        if (phone.isEmpty()) {
            throw new ValidationException("Phone number is required.");
        }

        if (!PHONE_PATTERN.matcher(phone).matches()) {
            throw new ValidationException(
                    "Invalid phone number. Use 07XXXXXXXX or +947XXXXXXXX.");
        }

        if (!email.isEmpty()) {

            if (!EMAIL_PATTERN.matcher(email).matches() || email.length() > 100) {
                throw new ValidationException("Invalid email address.");
            }

            if (customerDAO.emailExists(email, customer.getCustomerId())) {
                throw new ValidationException("This email is already used by another customer.");
            }
        }

        if (address.length() > 255) {
            throw new ValidationException("Address is too long (maximum 255 characters).");
        }

        // Save the cleaned values. Empty email -> NULL (the email column is UNIQUE)
        customer.setFullName(name);
        customer.setEmail(email.isEmpty() ? null : email);
        customer.setPhone(phone);
        customer.setAddress(address.isEmpty() ? null : address);
    }


    private String clean(String value) {
        return value == null ? "" : value.trim();
    }
}