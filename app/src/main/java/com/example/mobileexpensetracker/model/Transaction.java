package com.example.mobileexpensetracker.model;

public class Transaction {
    private long id;
    private String title;
    private long amount;
    private String type;
    private String category;
    private String date;
    private String description;

    public Transaction(
            String title,
            long amount,
            String type,
            String category,
            String date,
            String description
    ) {
        this.title = title;
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.date = date;
        this.description = description;
    }

    public Transaction(
            long id,
            String title,
            long amount,
            String type,
            String category,
            String date,
            String description
    ) {
        this(title, amount, type, category, date, description);
        this.id = id;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public long getAmount() {
        return amount;
    }

    public String getType() {
        return type;
    }

    public String getCategory() {
        return category;
    }

    public String getDate() {
        return date;
    }

    public String getDescription() {
        return description;
    }

}
