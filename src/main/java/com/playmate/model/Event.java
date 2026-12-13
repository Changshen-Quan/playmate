package com.playmate.model;

public class Event {
    private long id;
    private String title;
    private String category;
    private String location;
    private int capacity;

    public Event(long id, String title, String category, String location, int capacity) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.location = location;
        this.capacity = capacity;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }
}
