package org.chat.server.config;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.HashMap;
import java.util.Map;

public class DatabaseManager {
    private static final EntityManagerFactory emf;

    static {
        String dbUrl = System.getenv("DB_URL") != null ? System.getenv("DB_URL") : "jdbc:postgresql://localhost:5432/chatdb";
        String dbUser = System.getenv("DB_USER") != null ? System.getenv("DB_USER") : "chatuser";
        String dbPassword = System.getenv("DB_PASSWORD") != null ? System.getenv("DB_PASSWORD") : "chatpass123";
        String dbDriver = System.getenv("DB_DRIVER") != null ? System.getenv("DB_DRIVER") : "org.postgresql.Driver";

        Map<String, String> properties = new HashMap<>();
        properties.put("jakarta.persistence.jdbc.url", dbUrl);
        properties.put("jakarta.persistence.jdbc.user", dbUser);
        properties.put("jakarta.persistence.jdbc.password", dbPassword);
        properties.put("jakarta.persistence.jdbc.driver", dbDriver);
        properties.put("hibernate.hbm2ddl.auto", "update");
        properties.put("hibernate.show_sql", "true");
        properties.put("hibernate.format_sql", "true");

        emf = Persistence.createEntityManagerFactory("ChatPU", properties);
    }

    public static EntityManagerFactory getEntityManagerFactory() {
        return emf;
    }
}