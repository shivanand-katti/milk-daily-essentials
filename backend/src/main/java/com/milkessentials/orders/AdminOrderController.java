package com.milkessentials.orders;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Administrative order operations. All routes are protected by the
 * /api/v1/admin/** ADMIN rule in SecurityConfig.
 */
@RestController
@RequestMapping("/api/v1/admin/orders")
@CrossOrigin(origins = "*", allowedHeaders = {"Content-Type", "Authorization"},
        methods = {RequestMethod.GET, RequestMethod.PATCH, RequestMethod.OPTIONS})
public class AdminOrderController {
    private static final Set<String> ALLOWED_STATUSES = Set.of(
            "PENDING", "CONFIRMED", "PACKING", "OUT_FOR_DELIVERY", "DELIVERED", "CANCELLED");
    private final JdbcTemplate jdbc;

    public AdminOrderController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public record StatusRequest(
            @NotBlank @Pattern(regexp = "PENDING|CONFIRMED|PACKING|OUT_FOR_DELIVERY|DELIVERED|CANCELLED")
            String status) {}

    @GetMapping
    public List<Map<String, Object>> listOrders() {
        return jdbc.queryForList("""
                SELECT o.id, o.order_number, o.status, o.subtotal, o.delivery_fee,
                       o.discount_amount, o.total_amount, o.customer_note, o.placed_at,
                       c.full_name AS customer_name, c.phone AS customer_phone, c.email AS customer_email,
                       a.address_line1, a.address_line2, a.area, a.city, a.state, a.postal_code,
                       a.delivery_instructions
                FROM customer_orders o
                JOIN customers c ON c.id = o.customer_id
                LEFT JOIN customer_addresses a ON a.id = o.address_id
                ORDER BY o.placed_at DESC, o.id DESC
                LIMIT 250
                """);
    }

    @GetMapping("/{id}/items")
    public List<Map<String, Object>> orderItems(@PathVariable long id) {
        ensureOrderExists(id);
        return jdbc.queryForList("""
                SELECT product_name_snapshot AS product_name, sku_snapshot AS sku,
                       unit_snapshot AS unit, unit_price, quantity, line_total
                FROM order_items WHERE order_id = ? ORDER BY id
                """, id);
    }

    @PatchMapping("/{id}/status")
    public Map<String, Object> updateStatus(@PathVariable long id,
                                            @Valid @RequestBody StatusRequest request) {
        String status = request.status().trim().toUpperCase();
        if (!ALLOWED_STATUSES.contains(status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported order status.");
        }
        ensureOrderExists(id);
        jdbc.update("UPDATE customer_orders SET status = ? WHERE id = ?", status, id);
        return jdbc.queryForMap("""
                SELECT id, order_number, status, updated_at
                FROM customer_orders WHERE id = ?
                """, id);
    }

    private void ensureOrderExists(long id) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM customer_orders WHERE id = ?", Integer.class, id);
        if (count == null || count == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found.");
        }
    }
}
