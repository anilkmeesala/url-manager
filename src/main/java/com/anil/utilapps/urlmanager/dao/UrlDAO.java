package com.anil.utilapps.urlmanager.dao;

import com.anil.utilapps.urlmanager.model.UrlEntry;
import com.anil.utilapps.urlmanager.util.DatabaseHelper;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for UrlEntry CRUD operations
 * Handles all database interactions for URL entries
 */
public class UrlDAO {
    private final DatabaseHelper databaseHelper;

    public UrlDAO() {
        this.databaseHelper = DatabaseHelper.getInstance();
    }

    /**
     * Save a new URL entry to the database
     * @param urlEntry the URL entry to save
     * @return the saved URL entry with generated ID
     * @throws SQLException if database operation fails
     */
    public UrlEntry save(UrlEntry urlEntry) throws SQLException {
        String sql = "INSERT INTO urls (url, title, description, tags, date_added) VALUES (?, ?, ?, ?, ?)";
        
        try (PreparedStatement statement = databaseHelper.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, urlEntry.getUrl());
            statement.setString(2, urlEntry.getTitle());
            statement.setString(3, urlEntry.getDescription());
            statement.setString(4, urlEntry.getTags());
            statement.setTimestamp(5, Timestamp.valueOf(urlEntry.getDateAdded()));
            
            int affectedRows = statement.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Creating URL failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    urlEntry.setId(generatedKeys.getInt(1));
                } else {
                    throw new SQLException("Creating URL failed, no ID obtained.");
                }
            }
        }
        
        return urlEntry;
    }

    /**
     * Find a URL entry by ID
     * @param id the ID to search for
     * @return the URL entry if found, null otherwise
     * @throws SQLException if database operation fails
     */
    public UrlEntry findById(int id) throws SQLException {
        String sql = "SELECT id, url, title, description, tags, date_added FROM urls WHERE id = ?";
        
        try (PreparedStatement statement = databaseHelper.getConnection().prepareStatement(sql)) {
            statement.setInt(1, id);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return extractUrlFromResultSet(resultSet);
                }
            }
        }
        
        return null;
    }

    /**
     * Find all URL entries
     * @return list of all URL entries ordered by date added (newest first)
     * @throws SQLException if database operation fails
     */
    public List<UrlEntry> findAll() throws SQLException {
        List<UrlEntry> urls = new ArrayList<>();
        String sql = "SELECT id, url, title, description, tags, date_added FROM urls ORDER BY date_added DESC";
        
        try (Statement statement = databaseHelper.getConnection().createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            
            while (resultSet.next()) {
                urls.add(extractUrlFromResultSet(resultSet));
            }
        }
        
        return urls;
    }

    /**
     * Search URL entries by keyword
     * @param keyword the keyword to search for
     * @return list of matching URL entries
     * @throws SQLException if database operation fails
     */
    public List<UrlEntry> searchByKeyword(String keyword) throws SQLException {
        List<UrlEntry> urls = new ArrayList<>();
        String sql = """
            SELECT id, url, title, description, tags, date_added 
            FROM urls 
            WHERE title LIKE ? OR description LIKE ? OR tags LIKE ? OR url LIKE ?
            ORDER BY date_added DESC
            """;
        
        try (PreparedStatement statement = databaseHelper.getConnection().prepareStatement(sql)) {
            String searchPattern = "%" + keyword + "%";
            statement.setString(1, searchPattern);
            statement.setString(2, searchPattern);
            statement.setString(3, searchPattern);
            statement.setString(4, searchPattern);
            
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    urls.add(extractUrlFromResultSet(resultSet));
                }
            }
        }
        
        return urls;
    }

    /**
     * Update an existing URL entry
     * @param urlEntry the URL entry to update
     * @return the updated URL entry
     * @throws SQLException if database operation fails
     */
    public UrlEntry update(UrlEntry urlEntry) throws SQLException {
        String sql = "UPDATE urls SET url = ?, title = ?, description = ?, tags = ? WHERE id = ?";
        
        try (PreparedStatement statement = databaseHelper.getConnection().prepareStatement(sql)) {
            statement.setString(1, urlEntry.getUrl());
            statement.setString(2, urlEntry.getTitle());
            statement.setString(3, urlEntry.getDescription());
            statement.setString(4, urlEntry.getTags());
            statement.setInt(5, urlEntry.getId());
            
            int affectedRows = statement.executeUpdate();
            
            if (affectedRows == 0) {
                throw new SQLException("Updating URL failed, no rows affected.");
            }
        }
        
        return urlEntry;
    }

    /**
     * Delete a URL entry by ID
     * @param id the ID of the URL entry to delete
     * @return true if deletion was successful, false otherwise
     * @throws SQLException if database operation fails
     */
    public boolean deleteById(int id) throws SQLException {
        String sql = "DELETE FROM urls WHERE id = ?";
        
        try (PreparedStatement statement = databaseHelper.getConnection().prepareStatement(sql)) {
            statement.setInt(1, id);
            
            int affectedRows = statement.executeUpdate();
            return affectedRows > 0;
        }
    }

    /**
     * Get count of all URL entries
     * @return total count of URL entries
     * @throws SQLException if database operation fails
     */
    public int getCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM urls";
        
        try (Statement statement = databaseHelper.getConnection().createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        }
        
        return 0;
    }

    /**
     * Extract UrlEntry object from ResultSet
     * @param resultSet the result set from database query
     * @return UrlEntry object
     * @throws SQLException if data extraction fails
     */
    private UrlEntry extractUrlFromResultSet(ResultSet resultSet) throws SQLException {
        int id = resultSet.getInt("id");
        String url = resultSet.getString("url");
        String title = resultSet.getString("title");
        String description = resultSet.getString("description");
        String tags = resultSet.getString("tags");
        LocalDateTime dateAdded = resultSet.getTimestamp("date_added").toLocalDateTime();
        
        return new UrlEntry(id, url, title, description, tags, dateAdded);
    }
}