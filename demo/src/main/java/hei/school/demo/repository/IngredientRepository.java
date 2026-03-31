package hei.school.demo.repository;

import hei.school.demo.entity.*;

import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Repository
public class IngredientRepository {

    private final DataSource dataSource;

    public IngredientRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Ingredient findById(Integer id) {

        String sql =
                "select id, name, price, category from ingredient where id = ?";

        try (
                Connection connection = dataSource.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)
        ) {

            ps.setInt(1, id);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                return new Ingredient(
                        rs.getInt("id"),
                        rs.getString("name"),
                        CategoryEnum.valueOf(rs.getString("category")),
                        rs.getDouble("price"),
                        findStockMovementsByIngredientId(id)
                );
            }

            throw new RuntimeException("Ingredient not found");

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    public List<StockMovement> findStockMovementsByIngredientId(Integer id) {

        String sql = """
                select id, quantity, unit, type, creation_datetime
                from stock_movement
                where id_ingredient = ?
                """;

        List<StockMovement> stockList = new ArrayList<>();

        try (
                Connection connection = dataSource.getConnection();
                PreparedStatement ps = connection.prepareStatement(sql)
        ) {

            ps.setInt(1, id);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                StockMovement movement = new StockMovement();

                movement.setId(rs.getInt("id"));

                movement.setType(
                        MovementTypeEnum.valueOf(
                                rs.getString("type")
                        )
                );

                movement.setCreationDatetime(
                        rs.getTimestamp("creation_datetime")
                                .toInstant()
                );

                StockValue value = new StockValue();

                value.setQuantity(rs.getDouble("quantity"));

                value.setUnit(
                        Unit.valueOf(rs.getString("unit"))
                );

                movement.setValue(value);

                stockList.add(movement);
            }

        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        return stockList;
    }
}