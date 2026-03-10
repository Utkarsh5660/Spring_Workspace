package com.FE_OrderService.service;

import com.FE_OrderService.dto.OrderRequest;
import com.FE_OrderService.model.Order;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public interface OrderService {
    // CREATE
    Order placeOrder(OrderRequest request);

    // READ
    Optional<Order> getOrderById(String id);
    List<Order> getOrdersByUserEmail(String email);  // changed from getOrdersByUserId
    List<Order> getAllOrders();
    List<Order> getOrdersByStatus(String status);

    // UPDATE
    Optional<Order> updateOrderStatus(String id, String status);

    // DELETE
    boolean cancelOrder(String id);

}
