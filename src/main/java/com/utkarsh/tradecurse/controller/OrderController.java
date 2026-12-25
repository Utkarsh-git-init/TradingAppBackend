package com.utkarsh.tradecurse.controller;

import com.utkarsh.tradecurse.dto.OrderDto;
import com.utkarsh.tradecurse.dto.OrderResponse;
import com.utkarsh.tradecurse.enums.OrderStatus;
import com.utkarsh.tradecurse.model.UserPrincipal;
import com.utkarsh.tradecurse.service.OrderService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/order")
    public void placeOrder(@RequestBody OrderDto orderDto, @AuthenticationPrincipal UserPrincipal user){
        orderService.placeOrder(orderDto, user);
    }


    @DeleteMapping("/order/{orderId}")
    public void cancelOrder(@PathVariable Long orderId, @AuthenticationPrincipal UserPrincipal user) {
        orderService.cancelOrder(orderId, user);
    }



    @GetMapping("/orders")
    public List<OrderResponse> getOrderHistory(@RequestParam(required = false) OrderStatus status,
                                               @AuthenticationPrincipal UserPrincipal user) {
        return orderService.getOrderHistory(user, status);
    }

    @GetMapping("/orders/{orderId}")
    public OrderResponse getOrderDetails(@PathVariable Long orderId,
                                         @AuthenticationPrincipal UserPrincipal user) {
        return orderService.getOrderDetails(orderId, user);
    }

}
