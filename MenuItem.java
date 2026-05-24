package com.restaurant.model;

/**
 * Represents a single item on the restaurant menu.
 */
public class MenuItem {

    private final String id;
    private final String name;
    private final String description;
    private final double price;
    private final String category;
    private final String emoji;
    private final boolean popular;

    public MenuItem(String id, String name, String description,
                    double price, String category, String emoji, boolean popular) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.emoji = emoji;
        this.popular = popular;
    }

    // ── Getters ────────────────────────────────────────────────────────────────

    public String getId()          { return id; }
    public String getName()        { return name; }
    public String getDescription() { return description; }
    public double getPrice()       { return price; }
    public String getCategory()    { return category; }
    public String getEmoji()       { return emoji; }
    public boolean isPopular()     { return popular; }

    public String getFormattedPrice() {
        return String.format("$%.2f", price);
    }

    @Override
    public String toString() {
        return name + " (" + getFormattedPrice() + ")";
    }
}
