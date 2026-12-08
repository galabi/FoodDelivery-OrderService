package com.gal.orders.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class OrderTest {
    Order order;

    @BeforeEach
    public void setup() {
        order = new Order(1, "gal", "home", new ArrayList<>());
    }

    @Test
    public void newOrderStartsAsWaiting() {
        assertEquals(OrderStatus.WAITING, order.getStatus());
    }

    @Test
    public void priceIsSumOfAmountTimesPrice() {
        List<OrderItem> items = new ArrayList<>();
        items.add(new OrderItem(1, 5, 2, "pizza"));
        items.add(new OrderItem(2, 10, 3, "burger"));
        order = new Order(1, "gal", "home", items);
        assertEquals(40, order.getPrice());
    }

    @Test
    public void orderKeepsItsItemsWhenOriginalListChanges() {
        List<OrderItem> items = new ArrayList<>();
        items.add(new OrderItem(1, 5, 2, "pizza"));
        items.add(new OrderItem(2, 10, 3, "burger"));
        order = new Order(1, "gal", "home", items);

        items.clear();

        assertEquals(2, order.getItemsInOrder().size());
    }

    @Test
    public void itemsListCannotBeModified() {
        assertThrows(UnsupportedOperationException.class, () -> order.getItemsInOrder().clear());
    }
}
