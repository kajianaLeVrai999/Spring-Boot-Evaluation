package hei.school.demo.repository;

import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.time.Instant;

@Repository
public class StockMovementRepository {

    private final DataSource dataSource;

    public StockMovementRepository(
            DataSource dataSource
    ) {
        this.dataSource = dataSource;
    }

    public double getStockValueAt(
            Integer ingredientId,
            Instant instant
    ) {

        String sql = """
                SELECT COALESCE(
                SUM(
                CASE
                WHEN type='IN'
                THEN quantity
                WHEN type='OUT'
                THEN -quantity
                END
                ),0)
                FROM stock_movement
                WHERE id_ingredient=?
                AND creation_datetime<=?
                """;

        try (
                Connection connection =
                        dataSource.getConnection();

                PreparedStatement ps =
                        connection.prepareStatement(sql)
        ) {

            ps.setInt(1, ingredientId);

            ps.setTimestamp(
                    2,
                    Timestamp.from(instant)
            );

            ResultSet rs = ps.executeQuery();

            rs.next();

            return rs.getDouble(1);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}