package com.gal.orders.model;

// One line of an order: which dish, its price per item and the amount. Never changes once created.
public class OrderItem {
    private final int dishId, pricePerItem, amount;
    private final String dishName;

    public OrderItem(int dishId, int pricePerItem, int amount, String dishName) {
        this.dishId = dishId;
        this.pricePerItem = pricePerItem;
        this.amount = amount;
        this.dishName = dishName;
    }

    public String getDishName() {
        return dishName;
    }

    public int getAmount() {
        return amount;
    }

    public int getDishId() {
        return dishId;
    }

    public int getPricePerItem() {
        return pricePerItem;
    }

}
