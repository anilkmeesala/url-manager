package com.anil.utilapps.urlmanager.controller;

import com.anil.utilapps.urlmanager.dao.UrlDAO;
import com.anil.utilapps.urlmanager.model.UrlEntry;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Main controller for URL Manager application
 * Handles the main window with TableView and controls
 */
public class UrlManagerController implements Initializable {

    @FXML
    private TextField searchField;
    
    @FXML
    private TableView<UrlEntry> urlTableView;
    
    @FXML
    private TableColumn<UrlEntry, String> titleColumn;
    
    @FXML
    private TableColumn<UrlEntry, String> urlColumn;
    
    @FXML
    private TableColumn<UrlEntry, String> descriptionColumn;
    
    @FXML
    private TableColumn<UrlEntry, String> tagsColumn;
    
    @FXML
    private TableColumn<UrlEntry, LocalDateTime> dateAddedColumn;
    
    @FXML
    private TextField urlField;
    
    @FXML
    private TextField titleField;
    
    @FXML
    private TextArea descriptionArea;
    
    @FXML
    private TextField tagsField;
    
    @FXML
    private Label formStatusLabel;
    
    @FXML
    private Button saveButton;
    
    @FXML
    private Button clearButton;
    
    @FXML
    private Button deleteButton;
    
    @FXML
    private Button exportButton;
    
    @FXML
    private Button importButton;

    private UrlDAO urlDAO;
    private ObservableList<UrlEntry> urlList;
    private FilteredList<UrlEntry> filteredList;
    private UrlEntry currentEditingEntry;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        urlDAO = new UrlDAO();
        urlList = FXCollections.observableArrayList();
        
        setupTableView();
        loadAllURLs();
        setupSearchFilter();
        
        // Initially disable delete button
        deleteButton.setDisable(true);
        
        // Set up form validation
        urlField.textProperty().addListener((observable, oldValue, newValue) -> {
            saveButton.setDisable(newValue.trim().isEmpty());
        });
        
        // Handle table selection for editing
        urlTableView.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            boolean hasSelection = newSelection != null;
            deleteButton.setDisable(!hasSelection);
            
            if (hasSelection) {
                populateFormForEditing(newSelection);
            }
        });
    }

    /**
     * Setup the TableView columns and bind to ObservableList
     */
    private void setupTableView() {
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        urlColumn.setCellValueFactory(new PropertyValueFactory<>("url"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        tagsColumn.setCellValueFactory(new PropertyValueFactory<>("tags"));
        dateAddedColumn.setCellValueFactory(new PropertyValueFactory<>("dateAdded"));
        
        // Set column widths
        titleColumn.setPrefWidth(150);
        urlColumn.setPrefWidth(250);
        descriptionColumn.setPrefWidth(200);
        tagsColumn.setPrefWidth(120);
        dateAddedColumn.setPrefWidth(160);
        
        urlTableView.setItems(urlList);
    }

    /**
     * Setup dynamic search filtering as user types
     */
    private void setupSearchFilter() {
        filteredList = new FilteredList<>(urlList, p -> true);
        
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredList.setPredicate(urlEntry -> {
                // If filter text is empty, display all entries
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }
                
                String lowerCaseFilter = newValue.toLowerCase();
                
                // Check if any field contains the search text
                if (urlEntry.getTitle() != null && urlEntry.getTitle().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                }
                if (urlEntry.getUrl() != null && urlEntry.getUrl().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                }
                if (urlEntry.getDescription() != null && urlEntry.getDescription().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                }
                if (urlEntry.getTags() != null && urlEntry.getTags().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                }
                
                return false; // Does not match
            });
        });
        
        urlTableView.setItems(filteredList);
    }

    /**
     * Load all URL entries from database
     */
    private void loadAllURLs() {
        try {
            List<UrlEntry> urls = urlDAO.findAll();
            urlList.clear();
            urlList.addAll(urls);
        } catch (SQLException e) {
            showError("Database Error", "Failed to load URLs: " + e.getMessage());
        }
    }

    /**
     * Handle Save button click - saves the current form data
     */
    @FXML
    private void handleSave() {
        if (!validateInput()) {
            return;
        }

        try {
            if (currentEditingEntry == null) {
                // Create new entry
                UrlEntry newEntry = new UrlEntry(
                    urlField.getText().trim(),
                    titleField.getText().trim(),
                    descriptionArea.getText().trim(),
                    tagsField.getText().trim()
                );
                urlDAO.save(newEntry);
                showInfo("Success", "URL entry added successfully!");
                updateFormStatus("URL entry added successfully!", "#27ae60");
            } else {
                // Update existing entry
                currentEditingEntry.setUrl(urlField.getText().trim());
                currentEditingEntry.setTitle(titleField.getText().trim());
                currentEditingEntry.setDescription(descriptionArea.getText().trim());
                currentEditingEntry.setTags(tagsField.getText().trim());
                urlDAO.update(currentEditingEntry);
                showInfo("Success", "URL entry updated successfully!");
                updateFormStatus("URL entry updated successfully!", "#27ae60");
            }
            
            loadAllURLs();
            clearForm();
            
        } catch (SQLException e) {
            showError("Database Error", "Failed to save URL entry: " + e.getMessage());
            updateFormStatus("Error: " + e.getMessage(), "#e74c3c");
        }
    }

    /**
     * Handle Clear button click - clears the form
     */
    @FXML
    private void handleClear() {
        clearForm();
    }

    /**
     * Handle Delete button click - deletes selected URL entry
     */
    @FXML
    private void handleDelete() {
        UrlEntry selected = urlTableView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
            confirmDialog.setTitle("Confirm Delete");
            confirmDialog.setHeaderText("Delete URL Entry");
            confirmDialog.setContentText("Are you sure you want to delete this URL entry?");
            
            if (confirmDialog.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                try {
                    urlDAO.deleteById(selected.getId());
                    loadAllURLs();
                    showInfo("Success", "URL entry deleted successfully!");
                } catch (SQLException e) {
                    showError("Database Error", "Failed to delete URL: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Handle Export button click - exports URLs to CSV file
     */
    @FXML
    private void handleExport() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export URLs");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        
        File file = fileChooser.showSaveDialog(exportButton.getScene().getWindow());
        if (file != null) {
            try {
                exportToCSV(file);
                showInfo("Export Successful", "URLs exported to " + file.getName());
            } catch (IOException | SQLException e) {
                showError("Export Failed", "Failed to export URLs: " + e.getMessage());
            }
        }
    }

    /**
     * Handle Import button click - imports URLs from CSV file
     */
    @FXML
    private void handleImport() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Import URLs");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        
        File file = fileChooser.showOpenDialog(importButton.getScene().getWindow());
        if (file != null) {
            try {
                importFromCSV(file);
                loadAllURLs();
                showInfo("Import Successful", "URLs imported from " + file.getName());
            } catch (IOException | SQLException e) {
                showError("Import Failed", "Failed to import URLs: " + e.getMessage());
            }
        }
    }

    /**
     * Populate form fields for editing an existing entry
     */
    private void populateFormForEditing(UrlEntry entry) {
        currentEditingEntry = entry;
        urlField.setText(entry.getUrl());
        titleField.setText(entry.getTitle());
        descriptionArea.setText(entry.getDescription());
        tagsField.setText(entry.getTags());
        updateFormStatus("Editing: " + entry.getTitle(), "#3498db");
    }

    /**
     * Clear all form fields
     */
    private void clearForm() {
        currentEditingEntry = null;
        urlField.clear();
        titleField.clear();
        descriptionArea.clear();
        tagsField.clear();
        urlTableView.getSelectionModel().clearSelection();
        updateFormStatus("Ready to add new URL entry", "#7f8c8d");
    }

    /**
     * Update form status label
     */
    private void updateFormStatus(String message, String color) {
        formStatusLabel.setText(message);
        formStatusLabel.setStyle("-fx-text-fill: " + color + "; -fx-font-style: italic;");
    }

    /**
     * Validate form input
     */
    private boolean validateInput() {
        String url = urlField.getText().trim();
        
        if (url.isEmpty()) {
            showError("Validation Error", "URL field cannot be empty.");
            updateFormStatus("Error: URL field is required", "#e74c3c");
            urlField.requestFocus();
            return false;
        }
        
        // Basic URL validation
        if (!url.startsWith("http://") && !url.startsWith("https://") && !url.startsWith("ftp://")) {
            Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
            confirmDialog.setTitle("URL Format");
            confirmDialog.setHeaderText("URL Format Warning");
            confirmDialog.setContentText("The URL doesn't start with http://, https://, or ftp://. Do you want to continue?");
            
            if (confirmDialog.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
                urlField.requestFocus();
                return false;
            }
        }
        
        return true;
    }

    /**
     * Export URL entries to CSV file
     */
    private void exportToCSV(File file) throws IOException, SQLException {
        List<UrlEntry> urls = urlDAO.findAll();
        
        try (FileWriter writer = new FileWriter(file)) {
            // Write CSV header
            writer.append("ID,URL,Title,Description,Tags,Date Added\n");
            
            // Write data rows
            for (UrlEntry url : urls) {
                writer.append(String.valueOf(url.getId())).append(",");
                writer.append(escapeCsv(url.getUrl())).append(",");
                writer.append(escapeCsv(url.getTitle())).append(",");
                writer.append(escapeCsv(url.getDescription())).append(",");
                writer.append(escapeCsv(url.getTags())).append(",");
                writer.append(url.getDateAdded().toString()).append("\n");
            }
        }
    }

    /**
     * Import URL entries from CSV file
     */
    private void importFromCSV(File file) throws IOException, SQLException {
        List<String> lines = Files.readAllLines(file.toPath());
        
        // Skip header row
        for (int i = 1; i < lines.size(); i++) {
            String[] parts = lines.get(i).split(",", 6);
            if (parts.length >= 4) {
                UrlEntry entry = new UrlEntry(
                    parts[1], // URL
                    parts[2], // Title
                    parts[3], // Description
                    parts.length > 4 ? parts[4] : "" // Tags
                );
                urlDAO.save(entry);
            }
        }
    }

    /**
     * Escape CSV special characters
     */
    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    /**
     * Show error dialog
     */
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Show information dialog
     */
    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}