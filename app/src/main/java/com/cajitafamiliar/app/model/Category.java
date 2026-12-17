package com.cajitafamiliar.app.model;

public class Category {
    private long id;
    private String name;
    private String description;
    private double monthlyBudget;
    private String colorHex;
    private double totalSpent;

    public Category() {
    }

    public Category(long id, String name, String description, double monthlyBudget, String colorHex, double totalSpent) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.monthlyBudget = monthlyBudget;
        this.colorHex = colorHex;
        this.totalSpent = totalSpent;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getMonthlyBudget() {
        return monthlyBudget;
    }

    public void setMonthlyBudget(double monthlyBudget) {
        this.monthlyBudget = monthlyBudget;
    }

    public String getColorHex() {
        return colorHex;
    }

    public void setColorHex(String colorHex) {
        this.colorHex = colorHex;
    }

    public double getTotalSpent() {
        return totalSpent;
    }

    public void setTotalSpent(double totalSpent) {
        this.totalSpent = totalSpent;
    }

    public boolean isOverBudget() {
        return monthlyBudget > 0 && totalSpent > monthlyBudget;
    }

    @Override
    public String toString() {
        return name;
    }
}
