package com.example.mobileexpensetracker.model;

public enum TransactionType {
    INCOME("INCOME"),
    EXPENSE("EXPENSE");

    private final String label;

    TransactionType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
