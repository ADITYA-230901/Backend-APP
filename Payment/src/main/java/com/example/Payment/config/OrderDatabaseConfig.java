
package com.example.Payment.config;

import java.util.HashMap;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(
        basePackages = "com.example.Payment.order.repository",
        entityManagerFactoryRef = "orderEntityManagerFactory",
        transactionManagerRef = "orderTransactionManager"
)
public class OrderDatabaseConfig {

    @Autowired
    private Environment env;

    // Order EntityManagerFactory
    @Bean(name = "orderEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean orderEntityManagerFactory() {

        LocalContainerEntityManagerFactoryBean em =
                new LocalContainerEntityManagerFactoryBean();

        em.setDataSource(orderDataSource());

        em.setPackagesToScan("com.example.Payment.order.entity");

        HibernateJpaVendorAdapter vendorAdapter =
                new HibernateJpaVendorAdapter();

        em.setJpaVendorAdapter(vendorAdapter);

        Map<String, Object> properties = new HashMap<>();

        properties.put(
                "hibernate.hbm2ddl.auto",
                env.getProperty("spring.jpa.hibernate.ddl-auto")
        );

        properties.put(
                "hibernate.dialect",
                "org.hibernate.dialect.MySQLDialect"
        );

        em.setJpaPropertyMap(properties);

        return em;
    }

    // Order DataSource
    @Bean(name = "orderDataSource")
    public DataSource orderDataSource() {

        return DataSourceBuilder.create()
                .driverClassName(
                        env.getProperty(
                                "app.datasource.order.driver-class-name"
                        )
                )
                .url(
                        env.getProperty("app.datasource.order.url")
                )
                .username(
                        env.getProperty("app.datasource.order.username")
                )
                .password(
                        env.getProperty("app.datasource.order.password")
                )
                .build();
    }

    // Order TransactionManager
    @Bean(name = "orderTransactionManager")
    public PlatformTransactionManager orderTransactionManager() {

        JpaTransactionManager transactionManager =
                new JpaTransactionManager();

        transactionManager.setEntityManagerFactory(
                orderEntityManagerFactory().getObject()
        );

        return transactionManager;
    }
}
