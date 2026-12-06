package com.canteen;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class CanteenApplicationTests {
    @Autowired MenuItemRepository menu;

    @Test
    void menuIsSeeded() {
        assertTrue(menu.count() > 0);
    }

    @Test
    void orderStatusAdvances() {
        FoodOrder o = new FoodOrder("Sohan", "Tea x2", 20);
        assertEquals("PLACED", o.getStatus());
        o.advanceStatus();
        assertEquals("PREPARING", o.getStatus());
        o.advanceStatus();
        assertEquals("READY", o.getStatus());
    }

    @Test
    void orderGetsSixCharTrackingCode() {
        FoodOrder o = new FoodOrder("Sohan", "Tea x2", 20);
        assertEquals(6, o.getTrackingCode().length());
    }
}
