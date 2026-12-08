package com.gal.orders.model;

import java.util.List;

public class Order {
    private final int id;
    private final String customerName, address;
    private final List<OrderItem> itemsInOrder;
    private OrderStatus status = OrderStatus.WAITING;

    public Order(int id, String customerName, String address, List<OrderItem> itemsInOrder) {
        this.id = id;
        this.customerName = customerName;
        this.address = address;
        this.itemsInOrder = List.copyOf(itemsInOrder);
    }

    public int getId() {
        return id;
    }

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
