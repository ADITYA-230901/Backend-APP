
package com.example.Payment.config;

import java.util.HashMap;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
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
        basePackages = "com.example.Payment.payment.repository",
        entityManagerFactoryRef = "paymentEntityManager",
        transactionManagerRef = "paymentTransactionManager"
)
public class PaymentDatabaseConfig {

    @Autowired
    private Environment env;

    // Payment EntityManagerFactory
    @Primary
    @Bean(name = "paymentEntityManager")
    public LocalContainerEntityManagerFactoryBean paymentEntityManager() {

        LocalContainerEntityManagerFactoryBean em =
                new LocalContainerEntityManagerFactoryBean();

        em.setDataSource(paymentDataSource());

        em.setPackagesToScan("com.example.Payment.payment.entity");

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

    // Payment DataSource
    @Primary
    @Bean(name = "paymentDataSource")
    public DataSource paymentDataSource() {

        return DataSourceBuilder.create()
                .driverClassName(
                        env.getProperty(
                                "app.datasource.payment.driver-class-name"
                        )
                )
                .url(
                        env.getProperty("app.datasource.payment.url")
                )
                .username(
                        env.getProperty("app.datasource.payment.username")
                )
                .password(
                        env.getProperty("app.datasource.payment.password")
                )
                .build();
    }

    // Payment TransactionManager
    @Primary
    @Bean(name = "paymentTransactionManager")
    public PlatformTransactionManager paymentTransactionManager() {

        JpaTransactionManager transactionManager =
                new JpaTransactionManager();

        transactionManager.setEntityManagerFactory(
                paymentEntityManager().getObject()
        );

        return transactionManager;
    }
}
