package com.mittal.shopping.modules.order.controller;

import com.mittal.shopping.modules.order.dto.OrderResponse;
import com.mittal.shopping.modules.order.service.OrderService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@AllArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@AuthenticationPrincipal UserDetails userDetails) {

        String email = userDetails.getUsername();

        OrderResponse response = orderService.createOrder(email);

        return ResponseEntity.ok(response);

    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getMyOrders(@AuthenticationPrincipal UserDetails userDetails) {

        String email = userDetails.getUsername();

        List<OrderResponse> response = orderService.getMyOrder(email);

        return ResponseEntity.ok(response);

    }

}
