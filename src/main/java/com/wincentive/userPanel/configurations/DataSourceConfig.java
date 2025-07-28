package com.wincentive.userPanel.configurations;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import javax.sql.DataSource;

@Configuration
@EnableTransactionManagement
public class DataSourceConfig {

    @Primary
    @Bean(name = "readDataSource")
    public DataSource readDataSource(
            @Value("${spring.datasource.read.url}") String url,
            @Value("${spring.datasource.read.username}") String username,
            @Value("${spring.datasource.read.password}") String password,
            @Value("${spring.datasource.read.driver-class-name}") String driverClassName) {
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(url);
        dataSource.setUsername(username);
        dataSource.setPassword(password);
        dataSource.setDriverClassName(driverClassName);
        dataSource.setMaximumPoolSize(1);
        dataSource.setMinimumIdle(1);
        return dataSource;
    }

    @Bean(name = "writeDataSource")
    public DataSource writeDataSource(
            @Value("${spring.datasource.write.url}") String url,
            @Value("${spring.datasource.write.username}") String username,
            @Value("${spring.datasource.write.password}") String password,
            @Value("${spring.datasource.write.driver-class-name}") String driverClassName) {
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(url);
        dataSource.setUsername(username);
        dataSource.setPassword(password);
        dataSource.setDriverClassName(driverClassName);
        dataSource.setMaximumPoolSize(1);
        dataSource.setMinimumIdle(1);
        return dataSource;
    }

}
