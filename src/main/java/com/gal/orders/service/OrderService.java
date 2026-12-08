package com.gal.orders.service;

import com.gal.loadbalancing.IIncomingMessageRouter;
import com.gal.orders.model.Courier;
import com.gal.orders.model.Order;
import com.gal.orders.model.OrderItem;
import com.gal.orders.model.OrderStatus;
import com.gal.orders.repository.CourierRepository;
import com.gal.orders.repository.OrderRepository;

import java.util.List;

// Business logic for orders and couriers.
// The routing algorithm is received through its interface (Strategy pattern),
// so it can be swapped without changing this class.
public class OrderService {

    private final OrderRepository orderRepository;
    private final IIncomingMessageRouter<Order> router;
    private final CourierRepository courierRepository;

    public OrderService(OrderRepository orderRepository, CourierRepository courierRepository, IIncomingMessageRouter<Order> router) {
        this.orderRepository = orderRepository;
        this.router = router;
        this.courierRepository = courierRepository;
    }

    // Saves the order, then lets the routing algorithm pick a courier.
    // If no courier is available the order is removed again, so nothing is left half-done.
    public int placeOrder(String customerName, String address, List<OrderItem> items) {
        int id = orderRepository.addOrder(customerName, address, items);
        Order order = orderRepository.findById(id);
        try {
            router.assignToAvailableRouter(order);
        } catch (IllegalStateException e) {
            orderRepository.remove(id);
            throw new IllegalStateException("No couriers available", e);
        }
        order.setStatus(OrderStatus.ASSIGNED);

        return id;
    }

    public Order getOrder(int id) {
        return orderRepository.findById(id);
    }

    // Registers the courier's queue with the routing algorithm so it can receive orders.
    public int addCourier(String courierName) {
        int id = courierRepository.addCourier(courierName);
        router.addNewRouter(courierRepository.findById(id).getRouter());
        return id;
    }

    // The algorithm is asked first: if it refuses (last courier with orders),
    // the courier stays in the repository. Otherwise its orders move to other couriers.
    public void removeCourier(int courierId) {
        Courier courier = courierRepository.findById(courierId);
        if (courier == null) {
            throw new IllegalArgumentException("Courier not found");
        }
        try {
            router.removeRouter(courier.getRouter());
        } catch (IllegalStateException e) {
            throw new IllegalStateException("Cannot remove the last courier while he has orders", e);
        }

        courierRepository.remove(courier.getId());
    }

    // The courier takes its oldest order. The routing algorithm is updated
    // automatically through the router's load listener.
    public int pickUpNextOrder(int courierId) {
        Courier courier = courierRepository.findById(courierId);
        if (courier == null) {
            throw new IllegalArgumentException("Courier not found");
        }

        Order order = courier.pollOrder();
        if (order == null) {
            throw new IllegalStateException("Courier has no orders to pick up");
        }
        order.setStatus(OrderStatus.ON_THE_WAY);
        return order.getId();
    }

    // Only an order that was picked up (ON_THE_WAY) can be delivered.
    public void markDelivered(int orderId) {
        Order order = orderRepository.findById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Order not found");
        }
        if (order.getStatus() != OrderStatus.ON_THE_WAY) {
            throw new IllegalStateException("Order can't be marked delivered, current status: " + order.getStatus());
        }
        order.setStatus(OrderStatus.DELIVERED);
    }

    public Courier getCourier(int courierId) {
        return courierRepository.findById(courierId);
    }
}
