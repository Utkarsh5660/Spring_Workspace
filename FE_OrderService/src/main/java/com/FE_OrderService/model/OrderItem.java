package com.FE_OrderService.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderItem {
    private String id;
    private String orderId;
    private String menuId;
    private String menuName;    // Snapshot at order time
    private Double price;       // Snapshot at order time
    private Integer quantity;

}
