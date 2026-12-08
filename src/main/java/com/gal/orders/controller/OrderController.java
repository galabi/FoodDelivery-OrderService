package com.gal.orders.controller;

import com.gal.orders.model.Order;
import com.gal.orders.model.OrderItem;
import com.gal.orders.service.OrderService;

import java.util.List;


// Entry point of the order service: checks the input and passes it on to the service.
// No business logic here - the rules live in OrderService.
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Every item must exist and have a positive amount before the order reaches the service.
    public int placeOrder(String name, String address, List<OrderItem> orderItemList) {
        if (name == null || name.isBlank() || address == null || address.isBlank())
            throw new IllegalArgumentException("Name and address can't be empty");

        if (orderItemList == null || orderItemList.isEmpty())
            throw new IllegalArgumentException("Order must contain at least one item");

        for (OrderItem item : orderItemList) {
            if (item == null) throw new IllegalArgumentException("item is null");
            if (item.getAmount() <= 0) throw new IllegalArgumentException("item in order has amount <= 0");
            if (item.getPricePerItem() <= 0) throw new IllegalArgumentException("item price must be positive");
            if (item.getDishName() == null || item.getDishName().isBlank())
                throw new IllegalArgumentException("item name can't be empty");
        }
        return orderService.placeOrder(name, address, orderItemList);
    }

    public int addCourier(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name can't be empty");
        return orderService.addCourier(name);
    }

    // Ids are created by the repositories starting at 1, so 0 or less is never valid.
    public Order getOrder(int id) {
        if (id <= 0) throw new IllegalArgumentException("id can't be <= 0");
        return orderService.getOrder(id);
    }

    public void removeCourier(int courierId) {
        if (courierId <= 0) throw new IllegalArgumentException("id can't be <= 0");
        orderService.removeCourier(courierId);
    }

    public int pickUpNextOrder(int courierId) {
        if (courierId <= 0) throw new IllegalArgumentException("id can't be <= 0");
        return orderService.pickUpNextOrder(courierId);
    }

    public void markDelivered(int orderId) {
        if (orderId <= 0) throw new IllegalArgumentException("id can't be <= 0");
        orderService.markDelivered(orderId);
    }
}
