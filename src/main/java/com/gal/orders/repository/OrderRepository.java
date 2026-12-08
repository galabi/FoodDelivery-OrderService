package com.gal.orders.repository;

import com.gal.orders.model.Order;
import com.gal.orders.model.OrderItem;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Keeps orders in memory and gives each new one a unique id.
public class OrderRepository {

    private final Map<Integer, Order> orderMap = new HashMap<>();
    private int nextId = 1;

    public int addOrder(String customerName, String address, List<OrderItem> items) {
        Order order = new Order(nextId++, customerName, address, items);
        orderMap.put(order.getId(), order);
        return order.getId();
    }

    public Order findById(int id) {
        return orderMap.get(id);
    }

    public List<Order> findAll() {
        return List.copyOf(orderMap.values());
    }

    public void remove(int id) {
        orderMap.remove(id);
    }
}
