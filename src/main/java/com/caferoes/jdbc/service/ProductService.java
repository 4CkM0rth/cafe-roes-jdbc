package com.caferoes.jdbc.service;

import com.caferoes.jdbc.entity.Product;

import java.util.List;

/**
 * Lógica de negocio del módulo de inventario de productos.
 */
public interface ProductService {

    /**
     * Valida y registra un producto nuevo.
     *
     * @param product datos del producto
     * @return el producto guardado con su id
     */
    Product createProduct(Product product);

    /**
     * Consulta un producto por id.
     *
     * @param id identificador del producto
     * @return el producto encontrado
     */
    Product findById(Long id);

    /**
     * Consulta todos los productos.
     *
     * @return lista de productos
     */
    List<Product> findAll();

    /**
     * Busca productos por nombre o variedad. Si el texto está vacío devuelve todos.
     *
     * @param text texto a buscar
     * @return lista de productos que coinciden
     */
    List<Product> searchProducts(String text);

    /**
     * Valida y actualiza un producto existente.
     *
     * @param product producto con los datos nuevos
     * @return el producto actualizado
     */
    Product updateProduct(Product product);

    /**
     * Elimina un producto existente.
     *
     * @param id identificador del producto
     */
    void deleteProduct(Long id);
}
