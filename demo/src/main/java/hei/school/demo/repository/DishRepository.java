package hei.school.demo.repository;

import hei.school.demo.entity.Dish;
import hei.school.demo.entity.DishTypeEnum;

import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class DishRepository {

    private final DataSource dataSource;

    public DishRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public boolean existsByName(String name) {

        String sql =
                "select count(*) from dish where name = ?";

        try (
                Connection connection =
                        dataSource.getConnection();

                PreparedStatement ps =
                        connection.prepareStatement(sql)
        ) {

            ps.setString(1, name);

            ResultSet rs = ps.executeQuery();

            rs.next();

            return rs.getInt(1) > 0;

        } catch (Exception e) {

            throw new RuntimeException(e);

        }
    }


    public List<Dish> saveAll(
            List<Dish> dishes
    ) {

        String sql =
                """
                insert into dish(
                    id,
                    name,
                    dish_type,
                    selling_price
                )
                values (?, ?, ?::dish_type, ?)
                returning id
                """;

        List<Dish> saved =
                new ArrayList<>();

        try (
                Connection connection =
                        dataSource.getConnection()
        ) {

            connection.setAutoCommit(false);

            PreparedStatement ps =
                    connection.prepareStatement(sql);

            for (Dish dish : dishes) {

                ps.setInt(
                        1,
                        getNextSerialValue(
                                connection,
                                "dish",
                                "id"
                        )
                );

                ps.setString(
                        2,
                        dish.getName()
                );

                ps.setString(
                        3,
                        dish.getDishType().name()
                );

                ps.setDouble(
                        4,
                        dish.getPrice()
                );

                ResultSet rs =
                        ps.executeQuery();

                rs.next();

                dish.setId(
                        rs.getInt(1)
                );

                saved.add(dish);
            }

            connection.commit();

            return saved;

        } catch (Exception e) {

            throw new RuntimeException(e);

        }
    }


    public List<Dish> findAllFiltered(

            Double priceUnder,

            Double priceOver,

            String name
    ) {

        StringBuilder sql =
                new StringBuilder(
                        """
                        select id,
                               name,
                               dish_type,
                               selling_price
                        from dish
                        where 1=1
                        """
                );

        List<Object> params =
                new ArrayList<>();

        if (priceUnder != null) {

            sql.append(
                    " and selling_price < ?"
            );

            params.add(priceUnder);
        }

        if (priceOver != null) {

            sql.append(
                    " and selling_price > ?"
            );

            params.add(priceOver);
        }

        if (name != null) {

            sql.append(
                    " and name ilike ?"
            );

            params.add("%" + name + "%");
        }

        List<Dish> dishes =
                new ArrayList<>();

        try (
                Connection connection =
                        dataSource.getConnection();

                PreparedStatement ps =
                        connection.prepareStatement(
                                sql.toString()
                        )
        ) {

            for (
                    int i = 0;
                    i < params.size();
                    i++
            ) {

                ps.setObject(
                        i + 1,
                        params.get(i)
                );
            }

            ResultSet rs =
                    ps.executeQuery();

            while (rs.next()) {

                Dish dish =
                        new Dish();

                dish.setId(
                        rs.getInt("id")
                );

                dish.setName(
                        rs.getString("name")
                );

                dish.setDishType(
                        DishTypeEnum.valueOf(
                                rs.getString(
                                        "dish_type"
                                )
                        )
                );

                dish.setPrice(
                        rs.getDouble(
                                "selling_price"
                        )
                );

                dishes.add(dish);
            }

            return dishes;

        } catch (Exception e) {

            throw new RuntimeException(e);

        }
    }


    private int getNextSerialValue(

            Connection conn,

            String tableName,

            String columnName
    ) throws SQLException {

        String sql =
                "SELECT nextval(pg_get_serial_sequence(?, ?))";

        try (
                PreparedStatement ps =
                        conn.prepareStatement(sql)
        ) {

            ps.setString(1, tableName);

            ps.setString(2, columnName);

            ResultSet rs =
                    ps.executeQuery();

            rs.next();

            return rs.getInt(1);
        }
    }
}