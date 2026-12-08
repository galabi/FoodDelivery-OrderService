package com.gal.orders.controller;

import com.gal.loadbalancing.AlgorithmLoader;
import com.gal.orders.model.OrderItem;
import com.gal.orders.repository.CourierRepository;
import com.gal.orders.repository.OrderRepository;
import com.gal.orders.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class OrderControllerTest {

    private OrderController controller;
    private OrderRepository orderRepository;
    private List<OrderItem> items;

    @BeforeEach
    public void setup() {
        orderRepository = new OrderRepository();
        OrderService service = new OrderService(orderRepository, new CourierRepository(),
                AlgorithmLoader.loadRouter("LEAST_CONNECTIONS"));
        controller = new OrderController(service);
        controller.addCourier("Yossi");

        items = List.of(new OrderItem(1, 45, 2, "Pizza"));
    }


    @Test
    public void rejectsNullName() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.placeOrder(null, "Herzl 1", items));
    }

    @Test
    public void rejectsBlankName() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.placeOrder("  ", "Herzl 1", items));
    }

    @Test
    public void rejectsNullAddress() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.placeOrder("Dana", null, items));
    }

    @Test
    public void rejectsBlankAddress() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.placeOrder("Dana", "", items));
    }

    @Test
    public void rejectsNullItemList() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.placeOrder("Dana", "Herzl 1", null));
    }

    @Test
    public void rejectsEmptyItemList() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.placeOrder("Dana", "Herzl 1", List.of()));
    }

    @Test
    public void rejectsNullItem() {
        // List.of() does not allow null, so an ArrayList is used here.
        List<OrderItem> withNull = new ArrayList<>();
        withNull.add(null);

        assertThrows(IllegalArgumentException.class,
                () -> controller.placeOrder("Dana", "Herzl 1", withNull));
    }

    @Test
    public void rejectsZeroQuantity() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.placeOrder("Dana", "Herzl 1", List.of(new OrderItem(1, 45, 0, "Pizza"))));
    }

    @Test
    public void rejectsNegativeQuantity() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.placeOrder("Dana", "Herzl 1", List.of(new OrderItem(1, 45, -1, "Pizza"))));
    }

    @Test
    public void invalidOrderIsNotSaved() {
        assertThrows(IllegalArgumentException.class,
                () -> controller.placeOrder(null, "Herzl 1", items));

        assertTrue(orderRepository.findAll().isEmpty());
    }

    @Test
    public void validOrderReturnsId() {
        int orderId = controller.placeOrder("Dana", "Herzl 1", items);

        assertNotNull(controller.getOrder(orderId));
        assertEquals("Dana", controller.getOrder(orderId).getCustomerName());
    }


    @Test
    public void rejectsNullCourierName() {
        assertThrows(IllegalArgumentException.class, () -> controller.addCourier(null));
    }

    @Test
    public void rejectsBlankCourierName() {
        assertThrows(IllegalArgumentException.class, () -> controller.addCourier("  "));
    }


    @Test
    public void rejectsZeroOrNegativeIds() {
        String expected = "id can't be <= 0";

        assertEquals(expected, assertThrows(IllegalArgumentException.class,
                () -> controller.getOrder(0)).getMessage());
        assertEquals(expected, assertThrows(IllegalArgumentException.class,
                () -> controller.removeCourier(0)).getMessage());
        assertEquals(expected, assertThrows(IllegalArgumentException.class,
                () -> controller.pickUpNextOrder(0)).getMessage());
        assertEquals(expected, assertThrows(IllegalArgumentException.class,
                () -> controller.markDelivered(-1)).getMessage());
    }
}
