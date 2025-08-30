package com.anil.utilapps.urlmanager.model;

import java.time.LocalDateTime;

/**
 * UrlEntry class representing a URL entry with metadata.
 * Contains all necessary fields for storing URL information with title, description, and tags.
 */
public class UrlEntry {
    private int id;
    private String url;
    private String title;
    private String description;
    private String tags;
    private LocalDateTime dateAdded;

    /**
     * Default constructor
     */
    public UrlEntry() {}

    /**
     * Constructor with all fields
     * @param id unique identifier
     * @param url the URL string
     * @param title title of the URL
     * @param description description of the URL
     * @param tags tags associated with the URL
     * @param dateAdded date when the URL was added
     */
    public UrlEntry(int id, String url, String title, String description, String tags, LocalDateTime dateAdded) {
        this.id = id;
        this.url = url;
        this.title = title;
        this.description = description;
        this.tags = tags;
        this.dateAdded = dateAdded;
    }

    /**
     * Constructor without id (for new entries)
     * @param url the URL string
     * @param title title of the URL
     * @param description description of the URL
     * @param tags tags associated with the URL
     */
    public UrlEntry(String url, String title, String description, String tags) {
        this.url = url;
        this.title = title;
        this.description = description;
        this.tags = tags;
        this.dateAdded = LocalDateTime.now();
    }

    // Getters and Setters

    /**
     * Gets the unique identifier
     * @return the id
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the unique identifier
     * @param id the id to set
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Gets the URL string
     * @return the url
     */
    public String getUrl() {
        return url;
    }

    /**
     * Sets the URL string
     * @param url the url to set
     */
    public void setUrl(String url) {
        this.url = url;
    }

    /**
     * Gets the title
     * @return the title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Sets the title
     * @param title the title to set
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Gets the description
     * @return the description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the description
     * @param description the description to set
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Gets the tags
     * @return the tags
     */
    public String getTags() {
        return tags;
    }

    /**
     * Sets the tags
     * @param tags the tags to set
     */
    public void setTags(String tags) {
        this.tags = tags;
    }

    /**
     * Gets the date when the URL was added
     * @return the dateAdded
     */
    public LocalDateTime getDateAdded() {
        return dateAdded;
    }

    /**
     * Sets the date when the URL was added
     * @param dateAdded the dateAdded to set
     */
    public void setDateAdded(LocalDateTime dateAdded) {
        this.dateAdded = dateAdded;
    }

    /**
     * Returns a string representation of the UrlEntry
     * @return string representation of the object
     */
    @Override
    public String toString() {
        return "UrlEntry{" +
                "id=" + id +
                ", url='" + url + '\'' +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", tags='" + tags + '\'' +
                ", dateAdded=" + dateAdded +
                '}';
    }
}