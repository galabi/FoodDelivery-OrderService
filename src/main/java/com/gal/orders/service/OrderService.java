package com.gal.orders.service;

import com.gal.loadbalancing.IIncomingMessageRouter;
import com.gal.orders.model.Courier;
import com.gal.orders.model.Order;
import com.gal.orders.model.OrderItem;
import com.gal.orders.model.OrderStatus;
import com.gal.orders.repository.CourierRepository;
import com.gal.orders.repository.OrderRepository;

import java.util.List;

public class OrderService {

    private final OrderRepository orderRepository;
    private final IIncomingMessageRouter<Order> router;
    private final CourierRepository courierRepository;

    public OrderService(OrderRepository orderRepository, CourierRepository courierRepository,IIncomingMessageRouter<Order> router) {
        this.orderRepository = orderRepository;
        this.router = router;
        this.courierRepository = courierRepository;
    }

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

    public int addCourier(String courierName) {
        int id = courierRepository.addCourier(courierName);
        router.addNewRouter(courierRepository.findById(id).getRouter());
        return id;
    }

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

    public int pickUpNextOrder(int courierId){
        Courier courier = courierRepository.findById(courierId);
        if(courier == null){
            throw new IllegalArgumentException("Courier not found");
        }

        Order order = courier.pollOrder();
        if (order == null){
            throw new IllegalStateException("Courier has no orders to pick up");
        }
        order.setStatus(OrderStatus.ON_THE_WAY);
        return order.getId();
    }

    public void markDelivered(int orderId){
        Order order = orderRepository.findById(orderId);
        if (order == null){
            throw new IllegalArgumentException("Order not found");
        }
        if (order.getStatus() != OrderStatus.ON_THE_WAY){
            throw new IllegalStateException("Order can't be marked delivered, current status: " + order.getStatus());
        }
        order.setStatus(OrderStatus.DELIVERED);
    }

    public Courier getCourier(int courierId){
        return courierRepository.findById(courierId);
    }
}
