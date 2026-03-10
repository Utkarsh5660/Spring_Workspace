package com.FE_OrderService.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Order {
    private String id;
    private String userEmail;                    // From User Service
    private List<OrderItem> items;          // Not a DB column — populated manually
    private String status;                  // PENDING, CONFIRMED, DELIVERED etc.
    private Double totalAmount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
