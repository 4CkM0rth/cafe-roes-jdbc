package com.caferoes.jdbc.service.impl;

import com.caferoes.jdbc.dao.ProductDao;
import com.caferoes.jdbc.entity.Product;
import com.caferoes.jdbc.exception.InvalidProductException;
import com.caferoes.jdbc.exception.ProductNotFoundException;
import com.caferoes.jdbc.service.ProductService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * Implementación de las reglas de negocio de los productos.
 * Valida los datos antes de enviarlos al DAO.
 */
public class ProductServiceImpl implements ProductService {

    public static final Set<Integer> ALLOWED_PRESENTATIONS = Set.of(250, 500);
    public static final int MAX_NAME_LENGTH = 100;
    public static final int MAX_VARIETY_LENGTH = 50;

    private final ProductDao productDao;

    public ProductServiceImpl(ProductDao productDao) {
        this.productDao = productDao;
    }

    @Override
    public Product createProduct(Product product) {
        validateProduct(product);
        if (productDao.existsByName(product.getName(), null)) {
            throw new InvalidProductException("Ya existe un producto con el nombre \"" + product.getName() + "\"");
        }
        return productDao.create(product);
    }

    @Override
    public Product findById(Long id) {
        return productDao.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
    }

    @Override
    public List<Product> findAll() {
        return productDao.findAll();
    }

    @Override
    public List<Product> searchProducts(String text) {
        if (text == null || text.isBlank()) {
            return productDao.findAll();
        }
        return productDao.findByText(text);
    }

    @Override
    public Product updateProduct(Product product) {
        if (product.getId() == null) {
            throw new InvalidProductException("Para actualizar se necesita el id del producto");
        }
        validateProduct(product);
        if (productDao.existsByName(product.getName(), product.getId())) {
            throw new InvalidProductException("Ya existe otro producto con el nombre \"" + product.getName() + "\"");
        }
        if (!productDao.update(product)) {
            throw new ProductNotFoundException(product.getId());
        }
        return product;
    }

    @Override
    public void deleteProduct(Long id) {
        if (!productDao.delete(id)) {
            throw new ProductNotFoundException(id);
        }
    }

    /**
     * Revisa que el producto cumpla las reglas del negocio de Café Roes.
     *
     * @param product producto a validar
     * @throws InvalidProductException con el primer error encontrado
     */
    private void validateProduct(Product product) {
        if (product.getName() == null || product.getName().isBlank()) {
            throw new InvalidProductException("El nombre es obligatorio");
        }
        if (product.getName().trim().length() > MAX_NAME_LENGTH) {
            throw new InvalidProductException("El nombre no puede tener más de " + MAX_NAME_LENGTH + " caracteres");
        }
        if (product.getVariety() == null || product.getVariety().isBlank()) {
            throw new InvalidProductException("La variedad es obligatoria");
        }
        if (product.getVariety().trim().length() > MAX_VARIETY_LENGTH) {
            throw new InvalidProductException("La variedad no puede tener más de " + MAX_VARIETY_LENGTH + " caracteres");
        }
        if (!ALLOWED_PRESENTATIONS.contains(product.getPresentationGrams())) {
            throw new InvalidProductException("La presentación debe ser de 250 g o 500 g");
        }
        if (product.getGrindType() == null) {
            throw new InvalidProductException("El tipo de molienda es obligatorio");
        }
        if (product.getUnitPrice() == null || product.getUnitPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidProductException("El precio debe ser mayor que cero");
        }
        if (product.getStockQuantity() == null || product.getStockQuantity() < 0) {
            throw new InvalidProductException("El inventario no puede ser negativo");
        }
    }
}
