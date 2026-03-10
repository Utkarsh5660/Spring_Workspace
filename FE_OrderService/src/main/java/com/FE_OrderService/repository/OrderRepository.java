package com.FE_OrderService.repository;

import com.FE_OrderService.model.Order;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

import java.util.List;
import java.util.Optional;

@Repository
public class OrderRepository {

    private final JdbcTemplate jdbcTemplate;

    public OrderRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Order> orderRowMapper = (rs, rowNum) -> {
        Order order = new Order();
        order.setId(rs.getString("id"));
        order.setStatus(rs.getString("status"));
        order.setUserEmail(rs.getString("user_email"));
        order.setTotalAmount(rs.getDouble("total_amount"));
        order.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        order.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return order;
    };

    // ─── CREATE ───────────────────────────────────────────────────────────────

    public Order save(Order order) {
        String sql = """
            INSERT INTO order_service.orders (id, user_email, status, total_amount, created_at, updated_at)
            VALUES (gen_random_uuid(), ?, 'PENDING', ?, NOW(), NOW())
            RETURNING *
            """;
        return jdbcTemplate.queryForObject(sql, orderRowMapper,
                order.getUserEmail(),
                order.getTotalAmount()
        );
    }

    // ─── READ ─────────────────────────────────────────────────────────────────

    public Optional<Order> findById(String id) {
        String sql = "SELECT * FROM order_service.orders WHERE id = ?";
        return jdbcTemplate.query(sql, orderRowMapper, id)
                .stream()
                .findFirst();
    }

    public List<Order> findByUserEmail(String email) {
        String sql = "SELECT * FROM order_service.orders WHERE user_email = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, orderRowMapper, email);
    }

    public List<Order> findAll() {
        String sql = "SELECT * FROM order_service.orders ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, orderRowMapper);
    }

    public List<Order> findByStatus(String status) {
        String sql = "SELECT * FROM order_service.orders WHERE status = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, orderRowMapper, status);
    }

    // ─── UPDATE ───────────────────────────────────────────────────────────────

    public Optional<Order> updateStatus(String id, String status) {
        String sql = """
                UPDATE order_service.orders SET status = ?, updated_at = NOW()
                WHERE id = ?
                RETURNING *
                """;
        return jdbcTemplate.query(sql, orderRowMapper, status, id)
                .stream()
                .findFirst();
    }

    // ─── DELETE ───────────────────────────────────────────────────────────────

    public boolean deleteById(String id) {
        String sql = "DELETE FROM order_service.orders WHERE id = ?";
        return jdbcTemplate.update(sql, id) > 0;
    }

    // ─── EXISTS ───────────────────────────────────────────────────────────────

    public boolean existsById(String id) {
        String sql = "SELECT COUNT(*) FROM order_service.orders WHERE id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
        return count != null && count > 0;
    }
}