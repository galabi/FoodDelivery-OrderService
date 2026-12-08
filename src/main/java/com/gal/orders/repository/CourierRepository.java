package com.gal.orders.repository;

import com.gal.orders.model.Courier;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Keeps couriers in memory and gives each new one a unique id.
public class CourierRepository {

    private final Map<Integer, Courier> courierMap = new HashMap<>();
    private int nextId = 1;

    public int addCourier(String name) {
        Courier courier = new Courier(nextId++, name);
        courierMap.put(courier.getId(), courier);
        return courier.getId();
    }

    public Courier findById(int id) {
        return courierMap.get(id);
    }

    public List<Courier> findAll() {
        return List.copyOf(courierMap.values());
    }

    public void remove(int id) {
        courierMap.remove(id);
    }

}
