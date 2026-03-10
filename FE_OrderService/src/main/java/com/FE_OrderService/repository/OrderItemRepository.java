package com.FE_OrderService.repository;

import com.FE_OrderService.model.OrderItem;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class OrderItemRepository {

    private final JdbcTemplate jdbcTemplate;

    public OrderItemRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<OrderItem> orderItemRowMapper = (rs, rowNum) -> {
        OrderItem item = new OrderItem();
        item.setId(rs.getString("id"));
        item.setOrderId(rs.getString("order_id"));
        item.setMenuId(rs.getString("menu_id"));
        item.setMenuName(rs.getString("menu_name"));
        item.setPrice(rs.getDouble("price"));
        item.setQuantity(rs.getInt("quantity"));
        return item;
    };

    // ─── CREATE ───────────────────────────────────────────────────────────────

    public List<OrderItem> saveAll(List<OrderItem> items, String orderId) {
        String sql = """
                INSERT INTO order_service.order_items (id, order_id, menu_id, menu_name, price, quantity)
                VALUES (gen_random_uuid(), ?, ?, ?, ?, ?)
                RETURNING *
                """;
        List<OrderItem> saved = new ArrayList<>();
        for (OrderItem item : items) {
            OrderItem result = jdbcTemplate.queryForObject(sql, orderItemRowMapper,
                    orderId,
                    item.getMenuId(),
                    item.getMenuName(),
                    item.getPrice(),
                    item.getQuantity()
            );
            saved.add(result);
        }
        return saved;
    }

    // ─── READ ─────────────────────────────────────────────────────────────────

    public List<OrderItem> findByOrderId(String orderId) {
        String sql = "SELECT * FROM order_service.order_items WHERE order_id = ?";
        return jdbcTemplate.query(sql, orderItemRowMapper, orderId);
    }

    public Optional<OrderItem> findById(String id) {
        String sql = "SELECT * FROM order_service.order_items WHERE id = ?";
        return jdbcTemplate.query(sql, orderItemRowMapper, id)
                .stream()
                .findFirst();
    }

    // ─── UPDATE ───────────────────────────────────────────────────────────────

    public Optional<OrderItem> updateQuantity(String id, Integer quantity) {
        String sql = """
                UPDATE order_service.order_items SET quantity = ?
                WHERE id = ?
                RETURNING *
                """;
        return jdbcTemplate.query(sql, orderItemRowMapper, quantity, id)
                .stream()
                .findFirst();
    }

    // ─── DELETE ───────────────────────────────────────────────────────────────

    public boolean deleteById(String id) {
        String sql = "DELETE FROM order_service.order_items WHERE id = ?";
        return jdbcTemplate.update(sql, id) > 0;
    }

    public boolean deleteByOrderId(String orderId) {
        String sql = "DELETE FROM order_service.order_items WHERE order_id = ?";
        return jdbcTemplate.update(sql, orderId) > 0;
    }
}