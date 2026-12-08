package com.gal.orders.model;

import com.gal.loadbalancing.Router;

public class Courier {
    private final String name;
    private final int id;
    private final Router<Order> router;

    public Courier(int id,String name){
        this.name = name;
        this.id = id;
        router = new Router<>();
    }

    public String getName(){
        return name;
    }

    public int getId() {
        return id;
    }

    public int getQueueSize(){
        return router.getQueueSize();
    }

    public Order pollOrder(){
        return router.pollTask();
    }

    public Router<Order> getRouter() {
        return router;
    }
}
