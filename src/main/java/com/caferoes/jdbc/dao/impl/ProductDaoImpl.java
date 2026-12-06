package com.caferoes.jdbc.dao.impl;

import com.caferoes.jdbc.config.DatabaseConnection;
import com.caferoes.jdbc.dao.ProductDao;
import com.caferoes.jdbc.entity.GrindType;
import com.caferoes.jdbc.entity.Product;
import com.caferoes.jdbc.exception.DataAccessException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación JDBC del DAO de productos.
 *
 * <p>Todas las consultas usan PreparedStatement con parámetros (?) para evitar
 * inyección SQL, y try-with-resources para cerrar siempre la conexión,
 * el statement y el ResultSet.</p>
 */
public class ProductDaoImpl implements ProductDao {

    private static final String SELECT_COLUMNS =
            "SELECT id, name, variety, presentation_grams, grind_type, unit_price, "
            + "stock_quantity, is_active, created_at FROM products";

    private static final String SQL_INSERT =
            "INSERT INTO products (name, variety, presentation_grams, grind_type, unit_price, "
            + "stock_quantity, is_active) VALUES (?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_FIND_BY_ID = SELECT_COLUMNS + " WHERE id = ?";

    private static final String SQL_FIND_ALL = SELECT_COLUMNS + " ORDER BY name";

    private static final String SQL_FIND_BY_TEXT =
            SELECT_COLUMNS + " WHERE name LIKE ? OR variety LIKE ? ORDER BY name";

    private static final String SQL_EXISTS_BY_NAME =
            "SELECT COUNT(*) FROM products WHERE name = ? AND id <> ?";

    private static final String SQL_UPDATE =
            "UPDATE products SET name = ?, variety = ?, presentation_grams = ?, grind_type = ?, "
            + "unit_price = ?, stock_quantity = ?, is_active = ? WHERE id = ?";

    private static final String SQL_DELETE = "DELETE FROM products WHERE id = ?";

    private final DatabaseConnection databaseConnection;

    public ProductDaoImpl(DatabaseConnection databaseConnection) {
        this.databaseConnection = databaseConnection;
    }

    @Override
    public Product create(Product product) {
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_INSERT,
                     Statement.RETURN_GENERATED_KEYS)) {

            fillStatement(statement, product);
            statement.executeUpdate();

            // Se recupera el id AUTO_INCREMENT que generó MySQL
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    product.setId(generatedKeys.getLong(1));
                }
            }
            return product;
        } catch (SQLException e) {
            throw new DataAccessException("Error al insertar el producto: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Product> findById(Long id) {
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_BY_ID)) {

            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(mapRow(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error al consultar el producto " + id, e);
        }
    }

    @Override
    public List<Product> findAll() {
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_ALL);
             ResultSet resultSet = statement.executeQuery()) {

            return mapRows(resultSet);
        } catch (SQLException e) {
            throw new DataAccessException("Error al consultar los productos", e);
        }
    }

    @Override
    public List<Product> findByText(String text) {
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_FIND_BY_TEXT)) {

            String pattern = "%" + text.trim() + "%";
            statement.setString(1, pattern);
            statement.setString(2, pattern);
            try (ResultSet resultSet = statement.executeQuery()) {
                return mapRows(resultSet);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error al buscar productos por texto", e);
        }
    }

    @Override
    public boolean existsByName(String name, Long excludeId) {
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_EXISTS_BY_NAME)) {

            statement.setString(1, name.trim());
            statement.setLong(2, excludeId == null ? 0L : excludeId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error al validar el nombre del producto", e);
        }
    }

    @Override
    public boolean update(Product product) {
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_UPDATE)) {

            fillStatement(statement, product);
            statement.setLong(8, product.getId());
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Error al actualizar el producto " + product.getId(), e);
        }
    }

    @Override
    public boolean delete(Long id) {
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL_DELETE)) {

            statement.setLong(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Error al eliminar el producto " + id, e);
        }
    }

    /**
     * Pasa los datos del producto a los parámetros 1 a 7 del INSERT o del UPDATE.
     */
    private void fillStatement(PreparedStatement statement, Product product) throws SQLException {
        statement.setString(1, product.getName().trim());
        statement.setString(2, product.getVariety().trim());
        statement.setInt(3, product.getPresentationGrams());
        statement.setString(4, product.getGrindType().name());
        statement.setBigDecimal(5, product.getUnitPrice());
        statement.setInt(6, product.getStockQuantity());
        statement.setBoolean(7, product.isActive());
    }

    private List<Product> mapRows(ResultSet resultSet) throws SQLException {
        List<Product> products = new ArrayList<>();
        while (resultSet.next()) {
            products.add(mapRow(resultSet));
        }
        return products;
    }

    /**
     * Convierte la fila actual del ResultSet en un objeto Product.
     */
    private Product mapRow(ResultSet resultSet) throws SQLException {
        Product product = new Product();
        product.setId(resultSet.getLong("id"));
        product.setName(resultSet.getString("name"));
        product.setVariety(resultSet.getString("variety"));
        product.setPresentationGrams(resultSet.getInt("presentation_grams"));
        product.setGrindType(GrindType.valueOf(resultSet.getString("grind_type")));
        product.setUnitPrice(resultSet.getBigDecimal("unit_price"));
        product.setStockQuantity(resultSet.getInt("stock_quantity"));
        product.setActive(resultSet.getBoolean("is_active"));
        Timestamp createdAt = resultSet.getTimestamp("created_at");
        if (createdAt != null) {
            product.setCreatedAt(createdAt.toLocalDateTime());
        }
        return product;
    }
}
