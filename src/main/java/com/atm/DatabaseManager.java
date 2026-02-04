package com.atm;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Singleton class for managing EntityManagerFactory.
 * Implements thread-safe initialization via the holder pattern.
 *
 * This ensures only ONE instance of EntityManagerFactory exists
 * throughout the application lifecycle.
 */
public class DatabaseManager {

    private static final String DEFAULT_PERSISTENCE_UNIT = "atm-pu";
    private static final String TEST_PERSISTENCE_UNIT = "atm-pu-test";

    private static class Holder {
        private static final DatabaseManager INSTANCE = new DatabaseManager();
    }

    private final EntityManagerFactory entityManagerFactory;

    /**
     * Private constructor prevents direct instantiation.
     * Only accessible through getInstance() method.
     */
    private DatabaseManager() {
        String unitName = isJUnitPresent() ? TEST_PERSISTENCE_UNIT : DEFAULT_PERSISTENCE_UNIT;
        EntityManagerFactory emf;
        try {
            emf = Persistence.createEntityManagerFactory(unitName);
        } catch (RuntimeException ex) {
            java.util.Map<String, Object> props = new java.util.HashMap<>();
            props.put("jakarta.persistence.jdbc.driver", "org.h2.Driver");
            props.put("jakarta.persistence.jdbc.url", "jdbc:h2:mem:atm;DB_CLOSE_DELAY=-1;MODE=PostgreSQL");
            props.put("jakarta.persistence.jdbc.user", "sa");
            props.put("jakarta.persistence.jdbc.password", "");
            props.put("hibernate.dialect", "org.hibernate.dialect.H2Dialect");
            props.put("hibernate.hbm2ddl.auto", "update");
            props.put("hibernate.show_sql", "false");
            emf = Persistence.createEntityManagerFactory(unitName, props);
        }
        this.entityManagerFactory = emf;
    }

    /**
     * Thread-safe singleton accessor.
     *
     * @return the single DatabaseManager instance
     */
    public static DatabaseManager getInstance() {
        return Holder.INSTANCE;
    }

    private static boolean isJUnitPresent() {
        try {
            Class.forName("org.junit.jupiter.api.Test");
            return true;
        } catch (ClassNotFoundException ex) {
            return false;
        }
    }

    public EntityManager createEntityManager() {
        return entityManagerFactory.createEntityManager();
    }

    /**
     * Closes the EntityManagerFactory.
     * Should be called when application shuts down.
     */
    public void close() {
        if (entityManagerFactory.isOpen()) {
            entityManagerFactory.close();
        }
    }
}
