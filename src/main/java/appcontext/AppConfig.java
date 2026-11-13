package appcontext;

import org.hibernate.SessionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * APPCONTEXT - konfigurasi Spring (IoC container).
 *
 * Di sinilah komponen dirakit otomatis oleh Spring:
 *  - @ComponentScan memindai package dao, service, view untuk bean
 *  - @Bean SessionFactory menyediakan koneksi Hibernate
 *
 * proxyBeanMethods = false -> tidak perlu CGLIB, cukup ringan.
 */
@Configuration(proxyBeanMethods = false)
@ComponentScan(basePackages = {"dao", "service", "view"})
public class AppConfig {

    @Bean
    public SessionFactory sessionFactory() {
        return HibernateUtil.getSessionFactory();
    }
}
