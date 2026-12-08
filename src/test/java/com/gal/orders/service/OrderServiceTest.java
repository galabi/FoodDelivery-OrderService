package com.gal.orders.service;

import com.gal.loadbalancing.AlgorithmLoader;
import com.gal.orders.model.OrderStatus;
import com.gal.orders.repository.CourierRepository;
import com.gal.orders.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class OrderServiceTest {

    OrderService orderService;
    CourierRepository courierRepository;
    OrderRepository orderRepository;

    @BeforeEach
    public void setup() {
        courierRepository = new CourierRepository();
        orderRepository = new OrderRepository();
        orderService = new OrderService(orderRepository, courierRepository, AlgorithmLoader.loadRouter("LEAST_CONNECTIONS"));
    }

    @Test
    public void placeOrderAssignsOrderToCourier() {
        int courierId = orderService.addCourier("Yossi");
        int orderId = orderService.placeOrder("gal", "home", new ArrayList<>());

        assertEquals(OrderStatus.ASSIGNED, orderService.getOrder(orderId).getStatus());
    }

    @Test
    public void placeOrderReturnsIdOfSavedOrder() {
        orderService.addCourier("Gal");
        int orderId = orderService.placeOrder("gal", "home", new ArrayList<>());

        assertNotNull(orderService.getOrder(orderId));
        assertEquals("gal", orderService.getOrder(orderId).getCustomerName());
    }

    @Test
    public void placeOrderThrowsWhenNoCouriers() {
        assertThrows(IllegalStateException.class, () -> orderService.placeOrder("gal", "home", new ArrayList<>()));
    }

    @Test
    public void failedPlaceOrderSavesNothing() {
        assertThrows(IllegalStateException.class, () -> orderService.placeOrder("gal", "home", new ArrayList<>()));
        assertEquals(0, orderRepository.findAll().size());
    }

    @Test
    public void addedCourierReceivesOrders() {
        int courierId = orderService.addCourier("Gal");
        orderService.placeOrder("gal", "home", new ArrayList<>());

        assertEquals(1, courierRepository.findById(courierId).getQueueSize());
    }

    @Test
    public void removedCourierOrdersMoveToOtherCourier() {
        int courierId1 = orderService.addCourier("Gal");
        int courierId2 = orderService.addCourier("Or");
        orderService.placeOrder("gal", "home", new ArrayList<>());
        orderService.placeOrder("gal", "home", new ArrayList<>());
        orderService.placeOrder("gal", "home", new ArrayList<>());

        orderService.removeCourier(courierId1);
        assertEquals(3, courierRepository.findById(courierId2).getQueueSize());
    }

    @Test
    public void removedCourierIsDeletedFromRepository() {
        int courierId = orderService.addCourier("Gal");
        orderService.removeCourier(courierId);

        assertNull(courierRepository.findById(courierId));
    }

    @Test
    public void removeUnknownCourierThrows() {
        assertThrows(IllegalArgumentException.class, () -> orderService.removeCourier(999));
    }

    @Test
    public void removeLastCourierWithOrdersThrowsAndKeepsCourier() {
        int courierId = orderService.addCourier("Yossi");
        orderService.placeOrder("gal", "home", new ArrayList<>());

        assertThrows(IllegalStateException.class,
                () -> orderService.removeCourier(courierId));

        assertNotNull(courierRepository.findById(courierId));
        assertEquals(1, courierRepository.findById(courierId).getQueueSize());
    }


    @Test
    public void pickUpSetsStatusOnTheWay() {
        int courierId = orderService.addCourier("Yossi");
        int orderId = orderService.placeOrder("gal", "home", new ArrayList<>());
        orderService.pickUpNextOrder(courierId);

        assertEquals(OrderStatus.ON_THE_WAY, orderService.getOrder(orderId).getStatus());
    }


    @Test
    public void pickUpThrowsWhenCourierHasNoOrders() {
        int courierId = orderService.addCourier("Yossi");

        assertThrows(IllegalStateException.class, () -> orderService.pickUpNextOrder(courierId));
    }

    @Test
    public void pickUpThrowsForUnknownCourier() {
        assertThrows(IllegalArgumentException.class, () -> orderService.pickUpNextOrder(999));
    }

    @Test
    public void markDeliveredSetsStatusDelivered() {
        int courierId = orderService.addCourier("Yossi");
        orderService.placeOrder("gal", "home", new ArrayList<>());
        int orderId = orderService.pickUpNextOrder(courierId);
        orderService.markDelivered(orderId);

        assertEquals(OrderStatus.DELIVERED, orderService.getOrder(orderId).getStatus());
    }

    @Test
    public void markDeliveredThrowsWhenNotPickedUp() {
        int courierId = orderService.addCourier("Yossi");
        int orderId = orderService.placeOrder("gal", "home", new ArrayList<>());
        assertThrows(IllegalStateException.class, () -> orderService.markDelivered(orderId));
    }

    @Test
    public void markDeliveredThrowsWhenAlreadyDelivered() {
        int courierId = orderService.addCourier("Yossi");
        int orderId = orderService.placeOrder("gal", "home", new ArrayList<>());
        orderService.pickUpNextOrder(courierId);
        orderService.markDelivered(orderId);

        assertThrows(IllegalStateException.class, () -> orderService.markDelivered(orderId));
    }

    @Test
    public void markDeliveredThrowsForUnknownOrder() {
        assertThrows(IllegalArgumentException.class, () -> orderService.markDelivered(999));
    }
}
