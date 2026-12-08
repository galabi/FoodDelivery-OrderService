package com.gal.orders.repository;

import com.gal.orders.model.Order;
import com.gal.orders.model.OrderItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class OrderRepositoryTest {
    OrderRepository repo;
    List<OrderItem> items;

    @BeforeEach
    public void setup() {
        repo = new OrderRepository();

        items = new ArrayList<>();
        items.add(new OrderItem(1, 5, 2, "pizza"));
        items.add(new OrderItem(2, 10, 3, "burger"));
    }

    @Test
    public void generatesUniqueIds() {
        int id1 = repo.addOrder("gal", "home", items);
        int id2 = repo.addOrder("or", "home", items);

        assertNotEquals(id1, id2);
    }

    @Test
    public void findsSavedOrderById() {
        int id = repo.addOrder("gal", "home", items);

        assertEquals(id, repo.findById(id).getId());
    }

    @Test
    public void findByIdReturnsNullForUnknownId() {
        assertNull(repo.findById(999));
    }

    @Test
    public void findAllReturnsAllOrders() {
        repo.addOrder("gal", "home", items);
        repo.addOrder("or", "home", items);

        assertEquals(2, repo.findAll().size());
    }

    @Test
    public void findAllCannotBeModified() {
        repo.addOrder("gal", "home", items);

        assertThrows(UnsupportedOperationException.class, () -> repo.findAll().clear());
    }

    @Test
    public void removeDeletesOrder() {
        int id = repo.addOrder("gal", "home", items);
        repo.remove(id);

        assertNull(repo.findById(id));
    }
}
