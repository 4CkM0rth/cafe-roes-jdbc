package com.caferoes.jdbc.view;

import com.caferoes.jdbc.entity.GrindType;
import com.caferoes.jdbc.entity.Product;
import com.caferoes.jdbc.exception.DataAccessException;
import com.caferoes.jdbc.exception.InvalidProductException;
import com.caferoes.jdbc.exception.ProductNotFoundException;
import com.caferoes.jdbc.service.ProductService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

/**
 * Menú de consola del módulo de inventario de Café Roes.
 * Permite al administrador ejecutar las operaciones CRUD sobre los productos.
 */
public class ConsoleMenu {

    private static final int OPTION_LIST = 1;
    private static final int OPTION_SEARCH = 2;
    private static final int OPTION_CREATE = 3;
    private static final int OPTION_UPDATE = 4;
    private static final int OPTION_DELETE = 5;
    private static final int OPTION_EXIT = 0;

    private final ProductService productService;
    private final Scanner scanner;

    public ConsoleMenu(ProductService productService, Scanner scanner) {
        this.productService = productService;
        this.scanner = scanner;
    }

    /**
     * Muestra el menú hasta que el usuario elige salir.
     */
    public void start() {
        int selectedOption;
        do {
            printMenu();
            selectedOption = readInt("Seleccione una opción: ");
            executeOption(selectedOption);
        } while (selectedOption != OPTION_EXIT);
    }

    private void printMenu() {
        System.out.println();
        System.out.println("===== CAFÉ ROES - INVENTARIO DE PRODUCTOS =====");
        System.out.println(OPTION_LIST + ". Listar productos");
        System.out.println(OPTION_SEARCH + ". Buscar producto (por id o texto)");
        System.out.println(OPTION_CREATE + ". Registrar producto");
        System.out.println(OPTION_UPDATE + ". Actualizar producto");
        System.out.println(OPTION_DELETE + ". Eliminar producto");
        System.out.println(OPTION_EXIT + ". Salir");
    }

    private void executeOption(int selectedOption) {
        try {
            switch (selectedOption) {
                case OPTION_LIST -> listProducts();
                case OPTION_SEARCH -> searchProduct();
                case OPTION_CREATE -> createProduct();
                case OPTION_UPDATE -> updateProduct();
                case OPTION_DELETE -> deleteProduct();
                case OPTION_EXIT -> System.out.println("Hasta pronto.");
                default -> System.out.println("Opción no válida.");
            }
        } catch (InvalidProductException | ProductNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (DataAccessException e) {
            System.out.println("Error de base de datos: " + e.getMessage());
        }
    }

    private void listProducts() {
        printProducts(productService.findAll());
    }

    private void searchProduct() {
        String text = readText("Escriba el id o parte del nombre/variedad: ");
        if (text.matches("\\d+")) {
            System.out.println(productService.findById(Long.parseLong(text)));
        } else {
            printProducts(productService.searchProducts(text));
        }
    }

    private void createProduct() {
        System.out.println("--- Nuevo producto ---");
        Product product = new Product();
        readProductData(product);
        Product savedProduct = productService.createProduct(product);
        System.out.println("Producto registrado con id " + savedProduct.getId());
    }

    private void updateProduct() {
        long id = readInt("Id del producto a actualizar: ");
        Product product = productService.findById(id);
        System.out.println("Datos actuales: " + product);
        readProductData(product);
        String activeAnswer = readText("¿Producto activo? (s/n): ");
        product.setActive(!activeAnswer.equalsIgnoreCase("n"));
        productService.updateProduct(product);
        System.out.println("Producto actualizado correctamente.");
    }

    private void deleteProduct() {
        long id = readInt("Id del producto a eliminar: ");
        Product product = productService.findById(id);
        String confirmation = readText("¿Seguro que desea eliminar \"" + product.getName() + "\"? (s/n): ");
        if (confirmation.equalsIgnoreCase("s")) {
            productService.deleteProduct(id);
            System.out.println("Producto eliminado.");
        } else {
            System.out.println("Operación cancelada.");
        }
    }

    /**
     * Pide por teclado los datos de un producto y los asigna al objeto.
     */
    private void readProductData(Product product) {
        product.setName(readText("Nombre: "));
        product.setVariety(readText("Variedad (Catimor, Castillo, Bourbon Rosado): "));
        product.setPresentationGrams(readInt("Presentación en gramos (250 o 500): "));
        int grindOption = readInt("Molienda (1 = En grano, 2 = Molido): ");
        product.setGrindType(grindOption == 2 ? GrindType.GROUND : GrindType.WHOLE_BEAN);
        product.setUnitPrice(readDecimal("Precio unitario (COP): "));
        product.setStockQuantity(readInt("Cantidad en inventario: "));
    }

    private void printProducts(List<Product> products) {
        if (products.isEmpty()) {
            System.out.println("No se encontraron productos.");
            return;
        }
        products.forEach(product -> System.out.println(product
                + (product.hasLowStock() ? "  <- inventario bajo" : "")));
        System.out.println("Total: " + products.size() + " producto(s)");
    }

    private String readText(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    private int readInt(String message) {
        while (true) {
            String value = readText(message);
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("Debe escribir un número entero.");
            }
        }
    }

    private BigDecimal readDecimal(String message) {
        while (true) {
            String value = readText(message).replace(",", ".");
            try {
                return new BigDecimal(value);
            } catch (NumberFormatException e) {
                System.out.println("Debe escribir un valor numérico, por ejemplo 28000.");
            }
        }
    }
}
