package com.shubho.ecommerce.controller;

import com.shubho.ecommerce.payload.OrderDTO;
import com.shubho.ecommerce.payload.OrderRequestDTO;
import com.shubho.ecommerce.service.OrderService;
import com.shubho.ecommerce.util.AuthUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class OrderController {

    private final OrderService orderService;
    private final AuthUtil authUtil;

    public OrderController(OrderService orderService, AuthUtil authUtil) {
        this.orderService = orderService;
        this.authUtil = authUtil;
    }

    @PostMapping("/order")
    public ResponseEntity<OrderDTO> placeOrder(@RequestBody OrderRequestDTO orderRequestDTO) {
        OrderDTO orderDTO = orderService.placeOrder(orderRequestDTO, authUtil.loggedInEmail());
        return new ResponseEntity<>(orderDTO, HttpStatus.CREATED );
    }
}
