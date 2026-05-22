package com.agriServe.advisoryservice.entity;

/**
 * Enum for advisory content categories
 */
public enum Category {
    CROP("Crop Management"),
    SOIL("Soil Management"),
    MARKET("Market Information");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}

