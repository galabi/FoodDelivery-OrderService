package com.gal.orders.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CourierRepositoryTest {
    CourierRepository repo;

    @BeforeEach
    public void setup() {
        repo = new CourierRepository();
    }

    @Test
    public void addCourierReturnsUniqueIds() {
        int idGal = repo.addCourier("Gal");
        int idOr = repo.addCourier("Or");

        assertNotEquals(idGal, idOr);
    }

    @Test
    public void findsAddedCourierById() {
        int idGal = repo.addCourier("Gal");
        String name = repo.findById(idGal).getName();

        assertEquals("Gal", name);
    }

    @Test
    public void findByIdReturnsNullForUnknownId() {
        assertNull(repo.findById(999));
    }

    @Test
    public void findAllCannotBeModified() {
        repo.addCourier("gal");
        repo.addCourier("or");

        assertThrows(UnsupportedOperationException.class, () -> repo.findAll().clear());
    }

    @Test
    public void removeDeletesCourier() {
        int id = repo.addCourier("gal");
        repo.remove(id);

        assertNull(repo.findById(id));
    }
}
