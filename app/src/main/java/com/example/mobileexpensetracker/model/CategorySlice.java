package com.example.mobileexpensetracker.model;

public class CategorySlice {
    public final String label;
    public final float value;
    public final int color;

    public CategorySlice(String label, float value, int color) {
        this.label = label;
        this.value = value;
        this.color = color;
    }
}