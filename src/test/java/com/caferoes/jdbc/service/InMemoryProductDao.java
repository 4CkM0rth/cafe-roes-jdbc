package com.caferoes.jdbc.service;

import com.caferoes.jdbc.dao.ProductDao;
import com.caferoes.jdbc.entity.Product;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * DAO falso que guarda los productos en memoria.
 * Sirve para probar el servicio sin necesitar MySQL.
 */
class InMemoryProductDao implements ProductDao {

    private final Map<Long, Product> products = new LinkedHashMap<>();
    private long nextId = 1;

    @Override
    public Product create(Product product) {
        product.setId(nextId++);
        products.put(product.getId(), product);
        return product;
    }

    @Override
    public Optional<Product> findById(Long id) {
        return Optional.ofNullable(products.get(id));
    }

    @Override
    public List<Product> findAll() {
        List<Product> productList = new ArrayList<>(products.values());
        productList.sort(Comparator.comparing(Product::getName));
        return productList;
    }

    @Override
    public List<Product> findByText(String text) {
        String lowerText = text.toLowerCase();
        return findAll().stream()
                .filter(product -> product.getName().toLowerCase().contains(lowerText)
                        || product.getVariety().toLowerCase().contains(lowerText))
                .toList();
    }

    @Override
    public boolean existsByName(String name, Long excludeId) {
        return products.values().stream()
                .anyMatch(product -> product.getName().equalsIgnoreCase(name.trim())
                        && !product.getId().equals(excludeId));
    }

    @Override
    public boolean update(Product product) {
        return products.replace(product.getId(), product) != null;
    }

    @Override
    public boolean delete(Long id) {
        return products.remove(id) != null;
    }
}
