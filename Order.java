package com.restaurant.model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.UUID;

/**
 * Represents a customer's current order, containing ordered items
 * and metadata like table number and order time.
 */
public class Order {

    public enum Status { OPEN, SUBMITTED, PREPARING, READY, COMPLETED, CANCELLED }

    private static final double TAX_RATE   = 0.08;   // 8 % tax
    private static final double TIP_RATE   = 0.15;   // default 15 % tip suggestion

    private final String orderId;
    private final LocalDateTime createdAt;
    private int tableNumber;
    private String customerName;
    private Status status;
    private final ObservableList<OrderItem> items;
    private String notes;

    public Order(int tableNumber, String customerName) {
        this.orderId      = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.createdAt    = LocalDateTime.now();
        this.tableNumber  = tableNumber;
        this.customerName = customerName;
        this.status       = Status.OPEN;
        this.items        = FXCollections.observableArrayList();
        this.notes        = "";
    }

    // ── Item management ────────────────────────────────────────────────────────

    public void addItem(MenuItem menuItem) {
        Optional<OrderItem> existing = items.stream()
            .filter(i -> i.getMenuItem().getId().equals(menuItem.getId()))
            .findFirst();

        if (existing.isPresent()) {
            existing.get().setQuantity(existing.get().getQuantity() + 1);
        } else {
            items.add(new OrderItem(menuItem));
        }
    }

    public void removeItem(OrderItem item) {
        items.remove(item);
    }

    public void decrementItem(OrderItem item) {
        if (item.getQuantity() > 1) {
            item.setQuantity(item.getQuantity() - 1);
        } else {
            items.remove(item);
        }
    }

    public void clearItems() {
        items.clear();
    }

    // ── Price calculations ─────────────────────────────────────────────────────

    public double getSubtotal() {
        return items.stream().mapToDouble(OrderItem::getSubtotal).sum();
    }

    public double getTax() {
        return getSubtotal() * TAX_RATE;
    }

    public double getSuggestedTip() {
        return getSubtotal() * TIP_RATE;
    }

    public double getTotal() {
        return getSubtotal() + getTax();
    }

    public int getTotalItemCount() {
        return items.stream().mapToInt(OrderItem::getQuantity).sum();
    }

    // ── Formatting helpers ─────────────────────────────────────────────────────

    public String getFormattedSubtotal()     { return String.format("$%.2f", getSubtotal()); }
    public String getFormattedTax()          { return String.format("$%.2f", getTax()); }
    public String getFormattedTotal()        { return String.format("$%.2f", getTotal()); }
    public String getFormattedSuggestedTip() { return String.format("$%.2f", getSuggestedTip()); }

    public String getFormattedCreatedAt() {
        return createdAt.format(DateTimeFormatter.ofPattern("MMM dd, yyyy  hh:mm a"));
    }

    // ── Getters / Setters ──────────────────────────────────────────────────────

    public String getOrderId()              { return orderId; }
    public LocalDateTime getCreatedAt()     { return createdAt; }
    public int getTableNumber()             { return tableNumber; }
    public void setTableNumber(int t)       { this.tableNumber = t; }
    public String getCustomerName()         { return customerName; }
    public void setCustomerName(String n)   { this.customerName = n; }
    public Status getStatus()               { return status; }
    public void setStatus(Status s)         { this.status = s; }
    public ObservableList<OrderItem> getItems() { return items; }
    public String getNotes()                { return notes; }
    public void setNotes(String n)          { this.notes = n; }

    public boolean isEmpty() { return items.isEmpty(); }
}
