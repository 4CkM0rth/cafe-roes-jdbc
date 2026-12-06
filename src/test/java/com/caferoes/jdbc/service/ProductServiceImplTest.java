package com.caferoes.jdbc.service;

import com.caferoes.jdbc.entity.GrindType;
import com.caferoes.jdbc.entity.Product;
import com.caferoes.jdbc.exception.InvalidProductException;
import com.caferoes.jdbc.exception.ProductNotFoundException;
import com.caferoes.jdbc.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias de las reglas de negocio del servicio de productos.
 */
class ProductServiceImplTest {

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductServiceImpl(new InMemoryProductDao());
    }

    @Test
    @DisplayName("Registra un producto válido y le asigna id")
    void createProductWithValidData() {
        Product savedProduct = productService.createProduct(buildProduct("Castillo 250 g grano"));

        assertNotNull(savedProduct.getId());
        assertEquals(1, productService.findAll().size());
    }

    @Test
    @DisplayName("No permite registrar un producto sin nombre")
    void createProductWithoutName() {
        Product product = buildProduct("  ");

        InvalidProductException exception = assertThrows(InvalidProductException.class,
                () -> productService.createProduct(product));
        assertEquals("El nombre es obligatorio", exception.getMessage());
    }

    @Test
    @DisplayName("Solo acepta presentaciones de 250 g o 500 g")
    void createProductWithInvalidPresentation() {
        Product product = buildProduct("Castillo 1 kg");
        product.setPresentationGrams(1000);

        assertThrows(InvalidProductException.class, () -> productService.createProduct(product));
    }

    @Test
    @DisplayName("No permite precio en cero o negativo")
    void createProductWithInvalidPrice() {
        Product product = buildProduct("Catimor 250 g molido");
        product.setUnitPrice(BigDecimal.ZERO);

        assertThrows(InvalidProductException.class, () -> productService.createProduct(product));
    }

    @Test
    @DisplayName("No permite inventario negativo")
    void createProductWithNegativeStock() {
        Product product = buildProduct("Catimor 500 g molido");
        product.setStockQuantity(-1);

        assertThrows(InvalidProductException.class, () -> productService.createProduct(product));
    }

    @Test
    @DisplayName("No permite dos productos con el mismo nombre")
    void createProductWithDuplicatedName() {
        productService.createProduct(buildProduct("Bourbon Rosado 250 g"));

        assertThrows(InvalidProductException.class,
                () -> productService.createProduct(buildProduct("Bourbon Rosado 250 g")));
    }

    @Test
    @DisplayName("Busca productos por variedad sin importar mayúsculas")
    void searchProductsByVariety() {
        productService.createProduct(buildProduct("Producto A"));
        Product otherProduct = buildProduct("Producto B");
        otherProduct.setVariety("Bourbon Rosado");
        productService.createProduct(otherProduct);

        assertEquals(1, productService.searchProducts("bourbon").size());
        assertEquals(2, productService.searchProducts("").size());
    }

    @Test
    @DisplayName("Actualiza el precio y el inventario de un producto")
    void updateProduct() {
        Product product = productService.createProduct(buildProduct("Castillo 500 g"));
        product.setUnitPrice(new BigDecimal("55000"));
        product.setStockQuantity(3);

        productService.updateProduct(product);

        Product updatedProduct = productService.findById(product.getId());
        assertEquals(new BigDecimal("55000"), updatedProduct.getUnitPrice());
        assertTrue(updatedProduct.hasLowStock());
    }

    @Test
    @DisplayName("Elimina un producto y luego ya no se encuentra")
    void deleteProduct() {
        Product product = productService.createProduct(buildProduct("Catimor 250 g"));

        productService.deleteProduct(product.getId());

        assertThrows(ProductNotFoundException.class, () -> productService.findById(product.getId()));
        assertFalse(productService.findAll().contains(product));
    }

    @Test
    @DisplayName("Eliminar un id que no existe lanza ProductNotFoundException")
    void deleteNonExistingProduct() {
        assertThrows(ProductNotFoundException.class, () -> productService.deleteProduct(99L));
    }

    private Product buildProduct(String name) {
        Product product = new Product(name, "Castillo", 250, GrindType.WHOLE_BEAN);
        product.setUnitPrice(new BigDecimal("28000"));
        product.setStockQuantity(20);
        return product;
    }
}
