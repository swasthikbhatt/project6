package org.example.controller;

import org.example.entity.Order;
import org.example.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/order")
public class OrderController
{
    private final OrderService orderService;

    @Autowired
    public OrderController(OrderService orderService)
    {
        this.orderService = orderService;
    }

    @PostMapping("/placeOrder1")
    public ResponseEntity<String> placeOrder1(@RequestBody Order order)
    {
        orderService.placeOrder1(order);
        return ResponseEntity.ok("DONE");
    }

    @PostMapping("/placeOrder2")
    public ResponseEntity<String> placeOrder2(@RequestBody Order order)
    {
        orderService.placeOrder2(order);
        return ResponseEntity.ok("DONE");
    }

    @PostMapping("/placeOrder3")
    public ResponseEntity<String> placeOrder3(@RequestBody Order order)
    {
        orderService.placeOrder3(order);
        return ResponseEntity.ok("DONE");
    }

    // http://localhost:8081/api/order/placeOrder4
    @PostMapping("/placeOrder4")
    public ResponseEntity<String> placeOrder4(@RequestBody Order order)
    {
        orderService.placeOrder4(order);
        return ResponseEntity.ok("DONE");
    }

    // http://localhost:8081/api/order/placeOrder5
    @PostMapping("/placeOrder5")
    public ResponseEntity<String> placeOrder5(@RequestBody Order order)
    {
        orderService.placeOrder5(order);
        return ResponseEntity.ok("DONE");
    }

    // http://localhost:8081/api/order/placeOrder6
    @PostMapping("/placeOrder6")
    public ResponseEntity<String> placeOrder6(@RequestBody Order order)
    {
        orderService.placeOrder6(order);
        return ResponseEntity.ok("DONE");
    }

    // http://localhost:8081/api/order/placeOrder7
    @PostMapping("/placeOrder7")
    public ResponseEntity<String> placeOrder7(@RequestBody Order order)
    {
        orderService.placeOrder7(order);
        return ResponseEntity.ok("DONE");
    }

    // http://localhost:8081/api/order/placeOrder9
    @PostMapping("/placeOrder9")
    public ResponseEntity<String> placeOrder9(@RequestBody Order order)
    {
        orderService.placeOrder9(order);
        return ResponseEntity.ok("DONE");
    }
}