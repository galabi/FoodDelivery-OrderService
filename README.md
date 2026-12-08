# FoodDelivery-OrderService

The delivery microservice of a food delivery system, built for the Advanced Java course at HIT.
It manages **orders and couriers**: every new order is assigned to a courier by a load balancing
algorithm from [FoodDelivery-LoadBalancing](https://github.com/galabi/FoodDelivery-LoadBalancing).

## What it does

| Action | Rule |
|---|---|
| Add / remove a courier | A removed courier's orders move to the other couriers. The last courier can't leave while he still has orders |
| Place an order | Assigned to a courier by the routing algorithm. If there is no courier, the order is not saved |
| Pick up the next order | The courier takes his oldest order |
| Mark an order as delivered | Only after it was picked up |

Order lifecycle: `WAITING` → `ASSIGNED` → `ON_THE_WAY` → `DELIVERED`

## Architecture

A 3-layer architecture:

| Layer | Classes | Responsibility |
|---|---|---|
| Controller | `OrderController` | Entry point. Validates the input and passes it to the service |
| Service | `OrderService` | Business rules. Uses the routing algorithm through its interface |
| Repository | `OrderRepository`, `CourierRepository` | Keeps the data in memory and creates ids |
| Model | `Order`, `OrderItem`, `Courier`, `OrderStatus` | The data |

The routing algorithm is injected into `OrderService` through its constructor as an
`IIncomingMessageRouter<Order>` (Strategy pattern), and is created by name with `AlgorithmLoader`.
Switching the algorithm changes only one string:

```java
IIncomingMessageRouter<Order> router = AlgorithmLoader.loadRouter("LEAST_CONNECTIONS");
OrderService service = new OrderService(new OrderRepository(), new CourierRepository(), router);
OrderController controller = new OrderController(service);
```

## Project structure

```
lib/LoadBalancingAlgorithms.jar      the algorithm module
src/main/java/com/gal/orders         controller, service, repository, model
src/test/java/com/gal/orders         JUnit 5 tests
```

## Build and test

Requirements: Java 25 and IntelliJ IDEA (the project uses IntelliJ's own build system).
`lib/LoadBalancingAlgorithms.jar` is already set up as a dependency.

- **Tests:** right-click `src/test/java` → *Run 'All Tests'* (52 tests).
  They include tests for each layer and end-to-end tests (`OrderComponentTest`) that run the full
  flow through the controller with each of the three routing algorithms.
