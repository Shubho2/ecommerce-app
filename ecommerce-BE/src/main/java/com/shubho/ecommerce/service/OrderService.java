package com.shubho.ecommerce.service;

import com.shubho.ecommerce.payload.OrderDTO;
import com.shubho.ecommerce.payload.OrderRequestDTO;
import jakarta.transaction.Transactional;

public interface OrderService {
    @Transactional
    OrderDTO placeOrder(OrderRequestDTO orderRequestDTO, String email);
}
