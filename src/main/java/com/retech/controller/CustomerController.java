package com.retech.controller;

import com.retech.exception.ValidationException;
import com.retech.model.Customer;
import com.retech.service.CustomerService;
import com.retech.util.AlertUtil;

import javafx.animation.PauseTransition;

import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;

import javafx.fxml.FXML;

import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import javafx.util.Duration;

import java.sql.SQLException;


public class CustomerController {

    // FORM

    @FXML
    private TextField txtCustomerId;

    @FXML
    private TextField txtFullName;

    @FXML
    private TextField txtEmail;

    @FXML
    private TextField txtPhone;

    @FXML
    private TextField txtAddress;

    @FXML
    private Label lblMessage;

    @FXML
    private Button btnAdd;

    @FXML
    private Button btnUpdate;

    @FXML
    private Button btnDelete;

    @FXML
    private Button btnClear;

    // TABLE + SEARCH

    @FXML
    private TextField txtSearch;

    @FXML
    private Label lblCount;

    @FXML
    private TableView<Customer> tblCustomers;

    @FXML
    private TableColumn<Customer, String> colId;

    @FXML
    private TableColumn<Customer, String> colName;

    @FXML
    private TableColumn<Customer, String> colEmail;

    @FXML
    private TableColumn<Customer, String> colPhone;

    @FXML
    private TableColumn<Customer, String> colAddress;


    private final CustomerService customerService = new CustomerService();

    private final ObservableList<Customer> customers = FXCollections.observableArrayList();

    private FilteredList<Customer> filteredCustomers;

    private final PauseTransition messageTimer = new PauseTransition(Duration.seconds(5));

    // INITIALIZE

    @FXML
    public void initialize() {

        setupTable();

        setupSearch();

        setupButtons();

        lblMessage.visibleProperty().bind(lblMessage.textProperty().isNotEmpty());
        lblMessage.managedProperty().bind(lblMessage.textProperty().isNotEmpty());

        messageTimer.setOnFinished(e -> lblMessage.setText(""));

        loadCustomers();
    }


    private void setupTable() {

        colId.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDisplayId()));

        colName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFullName()));

        colEmail.setCellValueFactory(c -> new SimpleStringProperty(nullToEmpty(c.getValue().getEmail())));

        colPhone.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPhone()));

        colAddress.setCellValueFactory(c -> new SimpleStringProperty(nullToEmpty(c.getValue().getAddress())));

        tblCustomers.setPlaceholder(new Label("No customers found."));

        // Clicking a row fills the form
        tblCustomers.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, selected) -> {

            if (selected != null) {
                fillForm(selected);
            } else {
                txtCustomerId.clear();
            }
        });
    }


    private void setupSearch() {

        filteredCustomers = new FilteredList<>(customers, c -> true);

        SortedList<Customer> sortedCustomers = new SortedList<>(filteredCustomers);

        sortedCustomers.comparatorProperty().bind(tblCustomers.comparatorProperty());

        tblCustomers.setItems(sortedCustomers);

        txtSearch.textProperty().addListener((obs, oldValue, keyword) ->
                filteredCustomers.setPredicate(customer -> matchesSearch(customer, keyword)));

        lblCount.textProperty().bind(
                Bindings.size(filteredCustomers).asString("%d customer(s)"));
    }


    private void setupButtons() {

        var nothingSelected = tblCustomers.getSelectionModel().selectedItemProperty().isNull();

        btnAdd.disableProperty().bind(nothingSelected.not());

        btnUpdate.disableProperty().bind(nothingSelected);

        btnDelete.disableProperty().bind(nothingSelected);
    }


    private boolean matchesSearch(Customer customer, String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return true;
        }

        String key = keyword.trim().toLowerCase();

        return customer.getDisplayId().toLowerCase().contains(key)
                || customer.getFullName().toLowerCase().contains(key)
                || customer.getPhone().replace(" ", "").contains(key.replace(" ", ""));
    }


    // BUTTON ACTIONS

    @FXML
    private void handleAdd() {

        try {

            Customer saved = customerService.addCustomer(readForm(0));

            loadCustomers();

            clearForm();

            showMessage(saved.getDisplayId() + " added successfully.", true);

        } catch (ValidationException e) {

            showMessage(e.getMessage(), false);

        } catch (SQLException e) {

            showDatabaseError("add the customer", e);
        }
    }


    @FXML
    private void handleUpdate() {

        Customer selected = tblCustomers.getSelectionModel().getSelectedItem();

        if (selected == null) {
            return;
        }

        try {

            int id = selected.getCustomerId();

            customerService.updateCustomer(readForm(id));

            loadCustomers();

            selectById(id);

            showMessage(selected.getDisplayId() + " updated successfully.", true);

        } catch (ValidationException e) {

            showMessage(e.getMessage(), false);

        } catch (SQLException e) {

            showDatabaseError("update the customer", e);
        }
    }


    @FXML
    private void handleDelete() {

        Customer selected = tblCustomers.getSelectionModel().getSelectedItem();

        if (selected == null) {
            return;
        }

        boolean confirmed = AlertUtil.confirm(
                "Delete Customer",
                "Delete " + selected.getFullName() + " (" + selected.getDisplayId() + ")?",
                "This action cannot be undone.",
                "Yes, delete"
        );

        if (!confirmed) {
            return;
        }

        try {

            customerService.deleteCustomer(selected);

            loadCustomers();

            clearForm();

            showMessage(selected.getDisplayId() + " deleted.", true);

        } catch (ValidationException e) {

            showMessage(e.getMessage(), false);

        } catch (SQLException e) {

            showDatabaseError("delete the customer", e);
        }
    }


    @FXML
    private void handleClear() {

        clearForm();

        lblMessage.setText("");

        txtFullName.requestFocus();
    }

    // HELPERS

    private void loadCustomers() {

        try {

            customers.setAll(customerService.getAllCustomers());

        } catch (SQLException e) {

            showDatabaseError("load the customers", e);
        }
    }


    private Customer readForm(int customerId) {

        return new Customer(
                customerId,
                txtFullName.getText(),
                txtEmail.getText(),
                txtPhone.getText(),
                txtAddress.getText()
        );
    }


    private void fillForm(Customer customer) {

        txtCustomerId.setText(customer.getDisplayId());

        txtFullName.setText(customer.getFullName());

        txtEmail.setText(nullToEmpty(customer.getEmail()));

        txtPhone.setText(customer.getPhone());

        txtAddress.setText(nullToEmpty(customer.getAddress()));
    }


    private void clearForm() {

        tblCustomers.getSelectionModel().clearSelection();

        txtCustomerId.clear();

        txtFullName.clear();

        txtEmail.clear();

        txtPhone.clear();

        txtAddress.clear();
    }


    private void selectById(int customerId) {

        for (Customer customer : customers) {

            if (customer.getCustomerId() == customerId) {

                tblCustomers.getSelectionModel().select(customer);

                tblCustomers.scrollTo(customer);

                return;
            }
        }
    }


    private void showMessage(String text, boolean success) {

        lblMessage.setText(text);

        lblMessage.getStyleClass().removeAll("msg-success", "msg-error");

        lblMessage.getStyleClass().add(success ? "msg-success" : "msg-error");

        messageTimer.playFromStart();
    }


    private void showDatabaseError(String action, SQLException e) {

        e.printStackTrace();

        AlertUtil.showError("Database Error",
                "Could not " + action + ".\n\n" + e.getMessage());
    }


    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}