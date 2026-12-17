package com.cajitafamiliar.app.model;

public class Supplier {
    private long id;
    private String name;
    private String phone;
    private String email;
    private String categoryType;
    private String address;
    private String notes;

    public Supplier() {
    }

    public Supplier(long id, String name, String phone, String email, String categoryType, String address, String notes) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.categoryType = categoryType;
        this.address = address;
        this.notes = notes;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCategoryType() {
        return categoryType;
    }

    public void setCategoryType(String categoryType) {
        this.categoryType = categoryType;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    @Override
    public String toString() {
        return name;
    }
}
