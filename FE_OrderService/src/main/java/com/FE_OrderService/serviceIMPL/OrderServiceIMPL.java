package com.FE_OrderService.serviceIMPL;

import com.FE_OrderService.dto.OrderItemRequest;
import com.FE_OrderService.dto.OrderRequest;
import com.FE_OrderService.model.Menu;
import com.FE_OrderService.model.Order;
import com.FE_OrderService.model.OrderItem;
import com.FE_OrderService.repository.MenuRepository;
import com.FE_OrderService.repository.OrderItemRepository;
import com.FE_OrderService.repository.OrderRepository;
import com.FE_OrderService.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderServiceIMPL implements OrderService {
    @Autowired private final OrderRepository orderRepository;
    @Autowired private final OrderItemRepository orderItemRepository;
    @Autowired private final MenuRepository menuRepository;

    @Override
    public Order placeOrder(OrderRequest request) {

        List<OrderItem> items = new ArrayList<>();
        double total = 0.0;

        for (OrderItemRequest itemRequest : request.getItems()) {
            Menu menu = menuRepository.findById(itemRequest.getMenuId())
                    .orElseThrow(() -> new RuntimeException("Menu item not found: " + itemRequest.getMenuId()));

            if (!menu.getAvailable()) {
                throw new RuntimeException("Menu item not available: " + menu.getName());
            }

            OrderItem item = new OrderItem();
            item.setMenuId(menu.getId());
            item.setMenuName(menu.getName());
            item.setPrice(menu.getPrice());
            item.setQuantity(itemRequest.getQuantity());

            total += menu.getPrice() * itemRequest.getQuantity();
            items.add(item);
        }

        Order order = new Order();
        order.setUserEmail(request.getUserEmail());   // ✅ changed
        order.setTotalAmount(total);
        Order savedOrder = orderRepository.save(order);

        List<OrderItem> savedItems = orderItemRepository.saveAll(items, savedOrder.getId());
        savedOrder.setItems(savedItems);

        return savedOrder;
    }

    @Override
    public Optional<Order> getOrderById(String id) {
        return orderRepository.findById(id)
                .map(order -> {
                    order.setItems(orderItemRepository.findByOrderId(order.getId()));
                    return order;
                });
    }

    @Override
    public List<Order> getOrdersByUserEmail(String email) {   // ✅ changed
        return orderRepository.findByUserEmail(email)         // ✅ changed
                .stream()
                .map(order -> {
                    order.setItems(orderItemRepository.findByOrderId(order.getId()));
                    return order;
                })
                .toList();
    }

    @Override
    public List<Order> getAllOrders() {
        return orderRepository.findAll()
                .stream()
                .map(order -> {
                    order.setItems(orderItemRepository.findByOrderId(order.getId()));
                    return order;
                })
                .toList();
    }

    @Override
    public List<Order> getOrdersByStatus(String status) {
        return orderRepository.findByStatus(status)
                .stream()
                .map(order -> {
                    order.setItems(orderItemRepository.findByOrderId(order.getId()));
                    return order;
                })
                .toList();
    }

    @Override
    public Optional<Order> updateOrderStatus(String id, String status) {
        if (!orderRepository.existsById(id)) {
            throw new RuntimeException("Order not found: " + id);
        }
        return orderRepository.updateStatus(id, status);
    }

    @Override
    public boolean cancelOrder(String id) {
        if (!orderRepository.existsById(id)) {
            throw new RuntimeException("Order not found: " + id);
        }
        return orderRepository.deleteById(id);
    }

}
