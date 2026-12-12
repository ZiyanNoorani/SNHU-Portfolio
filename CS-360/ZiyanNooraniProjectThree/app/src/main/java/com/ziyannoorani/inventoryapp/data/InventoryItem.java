package com.ziyannoorani.inventoryapp.data;

import java.util.Objects;

/**
 * One row of the items table. Immutable, so the grid adapter can compare an
 * old list to a new list safely when it animates changes.
 */
public final class InventoryItem {

    /** Id used for items that have not been saved to the database yet. */
    public static final long NEW_ITEM_ID = -1L;

    private final long id;
    private final String name;
    private final int quantity;
    private final int lowStockThreshold;

    public InventoryItem(long id, String name, int quantity, int lowStockThreshold) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.lowStockThreshold = lowStockThreshold;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getLowStockThreshold() {
        return lowStockThreshold;
    }

    /** An item is low on stock once its count reaches the threshold or drops below it. */
    public boolean isLowStock() {
        return quantity <= lowStockThreshold;
    }

    /** Returns a copy with a new quantity. Negative values are clamped to zero. */
    public InventoryItem withQuantity(int newQuantity) {
        return new InventoryItem(id, name, Math.max(0, newQuantity), lowStockThreshold);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof InventoryItem)) return false;
        InventoryItem that = (InventoryItem) other;
        return id == that.id
                && quantity == that.quantity
                && lowStockThreshold == that.lowStockThreshold
                && Objects.equals(name, that.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, quantity, lowStockThreshold);
    }
}
