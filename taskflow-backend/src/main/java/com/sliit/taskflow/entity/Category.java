package com.sliit.taskflow.entity;

public enum Category {
    IT("it"),
    ACADEMIC("academic"),
    HOSTEL("hostel");

    private final String value;

    Category(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static Category fromValue(String value) {
        for (Category category : Category.values()) {
            if (category.value.equals(value)) {
                return category;
            }
        }
        throw new IllegalArgumentException("Unknown category: " + value);
    }
}