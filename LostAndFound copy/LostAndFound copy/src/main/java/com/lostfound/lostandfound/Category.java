package com.lostfound.lostandfound;

/** One row of item_categories (used to fill the category JComboBox). */
public class Category {
    private final int categoryId;
    private final String categoryName;

    public Category(int categoryId, String categoryName) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
    }

    public int getCategoryId() { return categoryId; }
    public String getCategoryName() { return categoryName; }

    // JComboBox shows whatever toString() returns
    @Override
    public String toString() { return categoryName; }
}
