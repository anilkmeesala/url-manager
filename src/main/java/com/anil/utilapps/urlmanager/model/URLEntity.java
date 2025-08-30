package com.anil.utilapps.urlmanager.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class URLEntity {
    private Long id;
    private String url;
    private String title;
    private String description;
    private String tags;
    private LocalDateTime dateAdded;

    public URLEntity() {}

    public URLEntity(String url, String title, String description, String tags) {
        this.url = url;
        this.title = title;
        this.description = description;
        this.tags = tags;
        this.dateAdded = LocalDateTime.now();
    }

    public URLEntity(Long id, String url, String title, String description, String tags, LocalDateTime dateAdded) {
        this.id = id;
        this.url = url;
        this.title = title;
        this.description = description;
        this.tags = tags;
        this.dateAdded = dateAdded;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public LocalDateTime getDateAdded() {
        return dateAdded;
    }

    public void setDateAdded(LocalDateTime dateAdded) {
        this.dateAdded = dateAdded;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        URLEntity urlEntity = (URLEntity) obj;
        return Objects.equals(id, urlEntity.id) &&
               Objects.equals(url, urlEntity.url) &&
               Objects.equals(title, urlEntity.title) &&
               Objects.equals(description, urlEntity.description) &&
               Objects.equals(tags, urlEntity.tags) &&
               Objects.equals(dateAdded, urlEntity.dateAdded);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, url, title, description, tags, dateAdded);
    }

    @Override
    public String toString() {
        return "URLEntity{" +
                "id=" + id +
                ", url='" + url + '\'' +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", tags='" + tags + '\'' +
                ", dateAdded=" + dateAdded +
                '}';
    }
}