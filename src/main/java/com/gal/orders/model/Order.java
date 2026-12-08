package com.gal.orders.model;

import java.util.List;

// An order to deliver. Starts as WAITING; only its status can change after it is created.
public class Order {
    private final int id;
    private final String customerName, address;
    private final List<OrderItem> itemsInOrder;
    private OrderStatus status = OrderStatus.WAITING;

    public Order(int id, String customerName, String address, List<OrderItem> itemsInOrder) {
        this.id = id;
        this.customerName = customerName;
        this.address = address;
        // A read-only copy, so the order can't be changed from outside.
        this.itemsInOrder = List.copyOf(itemsInOrder);
    }

    public int getId() {
        return id;
    }

    // Calculated from the items each time, so it always matches them.
    public int getPrice() {
        int price = 0;
        for (OrderItem item : itemsInOrder) {
            price += (item.getAmount() * item.getPricePerItem());
        }
        return price;
    }


    public List<OrderItem> getItemsInOrder() {
        return itemsInOrder;
    }

    public String getAddress() {
        return address;
    }

    public String getCustomerName() {
        return customerName;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }
}
