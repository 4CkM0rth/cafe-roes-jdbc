package com.caferoes.jdbc;

import com.caferoes.jdbc.config.DatabaseConnection;
import com.caferoes.jdbc.dao.ProductDao;
import com.caferoes.jdbc.dao.impl.ProductDaoImpl;
import com.caferoes.jdbc.service.ProductService;
import com.caferoes.jdbc.service.impl.ProductServiceImpl;
import com.caferoes.jdbc.view.ConsoleMenu;

import java.util.Scanner;

/**
 * Punto de entrada del módulo de inventario de productos de Café Roes.
 * Arma las capas (conexión, DAO, servicio y vista) y abre el menú.
 */
public final class CafeRoesJdbcApp {

    private CafeRoesJdbcApp() {
    }

    public static void main(String[] args) {
        DatabaseConnection databaseConnection = new DatabaseConnection();
        ProductDao productDao = new ProductDaoImpl(databaseConnection);
        ProductService productService = new ProductServiceImpl(productDao);

        System.out.println("Conectando a: " + databaseConnection.getUrl());
        try (Scanner scanner = new Scanner(System.in)) {
            new ConsoleMenu(productService, scanner).start();
        }
    }
}
