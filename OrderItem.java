package com.restaurant.model;

import javafx.beans.property.*;

/**
 * Represents a menu item added to the customer's order, with a quantity.
 */
public class OrderItem {

    private final MenuItem menuItem;
    private final IntegerProperty quantity;
    private final StringProperty specialInstructions;

    public OrderItem(MenuItem menuItem) {
        this(menuItem, 1, "");
    }

    public OrderItem(MenuItem menuItem, int quantity, String specialInstructions) {
        this.menuItem = menuItem;
        this.quantity = new SimpleIntegerProperty(quantity);
        this.specialInstructions = new SimpleStringProperty(specialInstructions);
    }

    // ── Computed values ────────────────────────────────────────────────────────

    public double getSubtotal() {
        return menuItem.getPrice() * quantity.get();
    }

    public String getFormattedSubtotal() {
        return String.format("$%.2f", getSubtotal());
    }

    // ── Properties ─────────────────────────────────────────────────────────────

    public MenuItem getMenuItem() { return menuItem; }

    public int getQuantity() { return quantity.get(); }
    public void setQuantity(int value) { quantity.set(value); }
    public IntegerProperty quantityProperty() { return quantity; }

    public String getSpecialInstructions() { return specialInstructions.get(); }
    public void setSpecialInstructions(String value) { specialInstructions.set(value); }
    public StringProperty specialInstructionsProperty() { return specialInstructions; }

    // ── Convenience delegated getters (for TableView) ─────────────────────────

    public String getName()        { return menuItem.getName(); }
    public double getUnitPrice()   { return menuItem.getPrice(); }
    public String getFormattedUnitPrice() { return menuItem.getFormattedPrice(); }
}
