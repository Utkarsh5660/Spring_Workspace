package com.FE_OrderService.repository;

import com.FE_OrderService.model.Menu;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class MenuRepository {

    private final JdbcTemplate jdbcTemplate;

    public MenuRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Menu> menuRowMapper = (rs, rowNum) -> {
        Menu menu = new Menu();
        menu.setId(rs.getString("id"));
        menu.setName(rs.getString("name"));
        menu.setDescription(rs.getString("description"));
        menu.setPrice(rs.getDouble("price"));
        menu.setAvailable(rs.getBoolean("available"));
        menu.setCategory(rs.getString("category"));
        return menu;
    };

    // ─── CREATE ───────────────────────────────────────────────────────────────

    public Menu save(Menu menu) {
        String sql = """
                INSERT INTO order_service.menus (id, name, description, price, available, category, created_at, updated_at)
                VALUES (gen_random_uuid(), ?, ?, ?, ?, ?, NOW(), NOW())
                RETURNING *
                """;
        return jdbcTemplate.queryForObject(sql, menuRowMapper,
                menu.getName(),
                menu.getDescription(),
                menu.getPrice(),
                menu.getAvailable(),
                menu.getCategory()
        );
    }

    // ─── READ ─────────────────────────────────────────────────────────────────

    public Optional<Menu> findById(String id) {
        String sql = "SELECT * FROM order_service.menus WHERE id = ?";
        return jdbcTemplate.query(sql, menuRowMapper, id)
                .stream()
                .findFirst();
    }

    public List<Menu> findAll() {
        String sql = "SELECT * FROM order_service.menus ORDER BY category, name";
        return jdbcTemplate.query(sql, menuRowMapper);
    }

    public List<Menu> findByCategory(String category) {
        String sql = "SELECT * FROM order_service.menus WHERE category = ? ORDER BY name";
        return jdbcTemplate.query(sql, menuRowMapper, category);
    }

    public List<Menu> findAllAvailable() {
        String sql = "SELECT * FROM order_service.menus WHERE available = TRUE ORDER BY category, name";
        return jdbcTemplate.query(sql, menuRowMapper);
    }

    // ─── UPDATE ───────────────────────────────────────────────────────────────

    public Optional<Menu> update(Menu menu) {
        String sql = """
                UPDATE order_service.menus SET name = ?, description = ?, price = ?, available = ?, category = ?, updated_at = NOW()
                WHERE id = ?
                RETURNING *
                """;
        return jdbcTemplate.query(sql, menuRowMapper,
                menu.getName(),
                menu.getDescription(),
                menu.getPrice(),
                menu.getAvailable(),
                menu.getCategory(),
                menu.getId()
        ).stream().findFirst();
    }

    public Optional<Menu> toggleAvailability(String id, boolean available) {
        String sql = """
                UPDATE order_service.menus SET available = ?, updated_at = NOW()
                WHERE id = ?
                RETURNING *
                """;
        return jdbcTemplate.query(sql, menuRowMapper, available, id)
                .stream()
                .findFirst();
    }

    // ─── DELETE ───────────────────────────────────────────────────────────────

    public boolean deleteById(String id) {
        String sql = "DELETE FROM order_service.menus WHERE id = ?";
        return jdbcTemplate.update(sql, id) > 0;
    }

    // ─── EXISTS ───────────────────────────────────────────────────────────────

    public boolean existsById(String id) {
        String sql = "SELECT COUNT(*) FROM order_service.menus WHERE id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
        return count != null && count > 0;
    }
}
