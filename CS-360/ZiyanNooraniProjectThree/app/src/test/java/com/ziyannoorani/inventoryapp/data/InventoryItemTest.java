package com.ziyannoorani.inventoryapp.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class InventoryItemTest {

    @Test
    public void lowStockAtOrBelowThreshold() {
        assertTrue(new InventoryItem(1, "Tape", 5, 5).isLowStock());
        assertTrue(new InventoryItem(1, "Tape", 0, 5).isLowStock());
        assertFalse(new InventoryItem(1, "Tape", 6, 5).isLowStock());
    }

    @Test
    public void withQuantityNeverGoesNegative() {
        InventoryItem item = new InventoryItem(1, "Tape", 0, 5);
        assertEquals(0, item.withQuantity(-1).getQuantity());
    }

    @Test
    public void withQuantityKeepsOtherFields() {
        InventoryItem item = new InventoryItem(7, "Tape", 10, 3).withQuantity(4);
        assertEquals(7, item.getId());
        assertEquals("Tape", item.getName());
        assertEquals(3, item.getLowStockThreshold());
    }

    @Test
    public void equalItemsCompareEqualForGridDiffing() {
        assertEquals(new InventoryItem(2, "Box", 3, 1), new InventoryItem(2, "Box", 3, 1));
    }
}
