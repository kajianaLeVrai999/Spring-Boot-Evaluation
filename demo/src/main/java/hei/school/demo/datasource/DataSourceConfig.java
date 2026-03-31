package hei.school.demo.datasource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

import org.springframework.jdbc.datasource.DriverManagerDataSource;

@Configuration
public class DataSourceConfig {

    @Bean
    public DataSource dataSource() {

        DriverManagerDataSource ds =
                new DriverManagerDataSource();

        ds.setDriverClassName("org.postgresql.Driver");

        ds.setUrl(
                "jdbc:postgresql://localhost:5432/mini_dish_db"
        );

        ds.setUsername("mini_dish_db_manager");

        ds.setPassword("123456");

        return ds;
    }
}