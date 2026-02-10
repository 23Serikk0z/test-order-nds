package kz.ser.order.dao.repository;


import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class StockRepository {

    private final JdbcTemplate jdbcTemplate;

    public boolean reserveStock(Long productId, Integer quantity) {
        int updated = jdbcTemplate.update("""
                UPDATE products SET stock_reserved = stock_reserved + ?
                WHERE id = ?
                AND stock_total - stock_reserved >= ?
                """, quantity, productId, quantity);

        return updated == 1;
    }

    public void releaseStock(Long productId, Integer quantity) {
        jdbcTemplate.update("""
                UPDATE products SET stock_reserved = stock_reserved - ?
                WHERE id = ?
                """, quantity, productId
        );
    }
}
