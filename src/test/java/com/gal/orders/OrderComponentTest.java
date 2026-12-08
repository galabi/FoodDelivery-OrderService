package com.gal.orders;

import com.gal.loadbalancing.AlgorithmLoader;
import com.gal.loadbalancing.IIncomingMessageRouter;
import com.gal.orders.controller.OrderController;
import com.gal.orders.model.Order;
import com.gal.orders.model.OrderItem;
import com.gal.orders.model.OrderStatus;
import com.gal.orders.repository.CourierRepository;
import com.gal.orders.repository.OrderRepository;
import com.gal.orders.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class OrderComponentTest {

    private final List<OrderItem> items = List.of(
            new OrderItem(1, 45, 2, "Pizza"),
            new OrderItem(2, 20, 1, "Salad"));

    private CourierRepository courierRepository;
    OrderController orderController;

    @BeforeEach
    public void setup() {
        IIncomingMessageRouter<Order> router = AlgorithmLoader.loadRouter("LEAST_CONNECTIONS");
        OrderRepository orderRepository = new OrderRepository();
        courierRepository = new CourierRepository();
        OrderService service = new OrderService(orderRepository, courierRepository, router);
        orderController = new OrderController(service);
    }

    @Test
    public void fullOrderFlowWithLoadedStrategy() {

        int courierId = orderController.addCourier("Yossi");
        int orderId = orderController.placeOrder("Dana", "Herzl 1", items);
        assertEquals(OrderStatus.ASSIGNED, orderController.getOrder(orderId).getStatus());

        int pickedId = orderController.pickUpNextOrder(courierId);
        assertEquals(orderId, pickedId);
        assertEquals(OrderStatus.ON_THE_WAY, orderController.getOrder(orderId).getStatus());

        orderController.markDelivered(orderId);
        assertEquals(OrderStatus.DELIVERED, orderController.getOrder(orderId).getStatus());
        assertEquals(110, orderController.getOrder(orderId).getPrice());
    }

    @Test
    public void ordersAreBalancedBetweenCouriers() {
        int courier1 = orderController.addCourier("Yossi");
        int courier2 = orderController.addCourier("Moshe");

        for (int i = 0; i < 4; i++) {
            orderController.placeOrder("Customer " + i, "Address " + i, items);
        }

        assertEquals(2, courierRepository.findById(courier1).getQueueSize());
        assertEquals(2, courierRepository.findById(courier2).getQueueSize());
    }

    @Test
    public void removingCourierKeepsOrdersFlowing() {
        int courier1 = orderController.addCourier("Yossi");
        int courier2 = orderController.addCourier("Moshe");
        int order1 = orderController.placeOrder("Dana", "Herzl 1", items);
        int order2 = orderController.placeOrder("Rina", "Herzl 2", items);

        orderController.removeCourier(courier1);

        // Both orders are now with courier 2, who can pick up and deliver them.
        int first = orderController.pickUpNextOrder(courier2);
        int second = orderController.pickUpNextOrder(courier2);
        orderController.markDelivered(first);
        orderController.markDelivered(second);

        assertEquals(OrderStatus.DELIVERED, orderController.getOrder(order1).getStatus());
        assertEquals(OrderStatus.DELIVERED, orderController.getOrder(order2).getStatus());
        assertNull(courierRepository.findById(courier1));
    }

    @Test
    public void invalidInputNeverReachesTheService() {
        int courierId = orderController.addCourier("Yossi");

        assertThrows(IllegalArgumentException.class,
                () -> orderController.placeOrder("Dana", "Herzl 1", List.of(new OrderItem(1, 45, 0, "Pizza"))));

        // The rejected order was never assigned to the courier.
        assertEquals(0, courierRepository.findById(courierId).getQueueSize());
    }
}
