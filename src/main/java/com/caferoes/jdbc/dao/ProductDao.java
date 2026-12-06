package com.caferoes.jdbc.dao;

import com.caferoes.jdbc.entity.Product;

import java.util.List;
import java.util.Optional;

/**
 * Operaciones de acceso a datos de la tabla products.
 * Define el CRUD: inserción, consulta, actualización y eliminación.
 */
public interface ProductDao {

    /**
     * Inserta un producto nuevo y le asigna el id generado por la base de datos.
     *
     * @param product producto a guardar (sin id)
     * @return el mismo producto con el id asignado
     */
    Product create(Product product);

    /**
     * Busca un producto por su llave primaria.
     *
     * @param id identificador del producto
     * @return el producto si existe, o vacío si no
     */
    Optional<Product> findById(Long id);

    /**
     * Consulta todos los productos ordenados por nombre.
     *
     * @return lista de productos
     */
    List<Product> findAll();

    /**
     * Busca productos cuyo nombre o variedad contenga el texto indicado.
     *
     * @param text texto a buscar
     * @return lista de productos que coinciden
     */
    List<Product> findByText(String text);

    /**
     * Indica si ya existe otro producto con el mismo nombre.
     *
     * @param name      nombre a validar
     * @param excludeId id que se debe ignorar (al actualizar), puede ser null
     * @return true si el nombre ya está en uso
     */
    boolean existsByName(String name, Long excludeId);

    /**
     * Actualiza todos los datos de un producto existente.
     *
     * @param product producto con los datos nuevos (debe tener id)
     * @return true si se actualizó alguna fila
     */
    boolean update(Product product);

    /**
     * Elimina un producto por su id.
     *
     * @param id identificador del producto
     * @return true si se eliminó alguna fila
     */
    boolean delete(Long id);
}
