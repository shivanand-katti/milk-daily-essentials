-- V3: Initial launch focuses on milk and milk-based products.
-- Keep non-dairy starter products in the database for a later expansion,
-- but do not expose them in the customer catalog at launch.
UPDATE products p
JOIN categories c ON c.id = p.category_id
SET p.is_available = FALSE
WHERE c.slug <> 'milk-dairy';
