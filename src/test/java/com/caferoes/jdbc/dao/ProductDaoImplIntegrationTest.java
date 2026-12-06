package com.caferoes.jdbc.dao;

import com.caferoes.jdbc.config.DatabaseConnection;
import com.caferoes.jdbc.dao.impl.ProductDaoImpl;
import com.caferoes.jdbc.entity.GrindType;
import com.caferoes.jdbc.entity.Product;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Prueba de integración del CRUD JDBC contra la base de datos real.
 * Si MySQL no está disponible la prueba se omite (no falla).
 */
class ProductDaoImplIntegrationTest {

    private static ProductDao productDao;
    private static boolean isDatabaseAvailable;

    @BeforeAll
    static void setUpDatabase() {
        DatabaseConnection databaseConnection = new DatabaseConnection();
        try (Connection connection = databaseConnection.getConnection()) {
            isDatabaseAvailable = connection.isValid(2);
        } catch (Exception e) {
            isDatabaseAvailable = false;
        }
        productDao = new ProductDaoImpl(databaseConnection);
    }

    @Test
    @DisplayName("CRUD completo con JDBC: insertar, consultar, actualizar y eliminar")
    void fullCrudCycle() {
        assumeTrue(isDatabaseAvailable, "MySQL no está disponible, se omite la prueba");

        // 1. Inserción
        Product product = new Product("Producto prueba JDBC " + System.currentTimeMillis(),
                "Castillo", 250, GrindType.GROUND);
        product.setUnitPrice(new BigDecimal("30000.00"));
        product.setStockQuantity(10);
        productDao.create(product);
        assertNotNull(product.getId());

        // 2. Consulta
        Optional<Product> foundProduct = productDao.findById(product.getId());
        assertTrue(foundProduct.isPresent());
        assertEquals(GrindType.GROUND, foundProduct.get().getGrindType());
        assertTrue(productDao.existsByName(product.getName(), null));

        // 3. Actualización
        product.setUnitPrice(new BigDecimal("31500.00"));
        product.setStockQuantity(2);
        assertTrue(productDao.update(product));
        Product updatedProduct = productDao.findById(product.getId()).orElseThrow();
        assertEquals(0, new BigDecimal("31500").compareTo(updatedProduct.getUnitPrice()));
        assertTrue(updatedProduct.hasLowStock());

        // 4. Eliminación
        assertTrue(productDao.delete(product.getId()));
        assertFalse(productDao.findById(product.getId()).isPresent());
    }
}
