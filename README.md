# Café Roes - Módulo de inventario de productos (JDBC)

**Evidencia:** GA7-220501096-AA2-EV01 - Codificación de módulos del software
**Aprendiz:** Jhoan Sebastian Rojas Cortes - Ficha 3336240
**Programa:** Tecnología en Análisis y Desarrollo de Software - SENA

Módulo del proyecto formativo **Café Roes** (plataforma web de venta de café especial de Guadalupe, Huila).
Corresponde a la gestión de inventario del **Panel administrativo**: permite registrar, consultar,
actualizar y eliminar las presentaciones de café (250 g y 500 g, en grano o molido) conectándose a
MySQL por medio de **JDBC**.

## Tecnologías

| Componente | Tecnología |
|---|---|
| Lenguaje | Java 17 |
| Acceso a datos | JDBC (`DriverManager`, `PreparedStatement`, `ResultSet`) |
| Base de datos | MySQL 8 (driver `mysql-connector-j`) |
| Construcción | Maven |
| Pruebas | JUnit 5 |
| Versionamiento | Git y GitHub |

## Estructura del proyecto

```
cafe-roes-jdbc/
├── pom.xml
├── sql/schema.sql                      Script de la base de datos y datos iniciales
└── src/
    ├── main/java/com/caferoes/jdbc/
    │   ├── CafeRoesJdbcApp.java        Clase principal
    │   ├── config/DatabaseConnection   Conexión JDBC (lee variables de entorno o db.properties)
    │   ├── entity/Product, GrindType   Entidad y enum del dominio
    │   ├── dao/ProductDao              Interfaz del CRUD
    │   ├── dao/impl/ProductDaoImpl     Implementación con JDBC
    │   ├── service/ProductService      Reglas de negocio
    │   ├── service/impl/...            Validaciones
    │   ├── exception/                  Excepciones propias
    │   └── view/ConsoleMenu            Menú de consola
    ├── main/resources/db.properties
    └── test/java/com/caferoes/jdbc/    Pruebas unitarias y de integración
```

## Operaciones CRUD

| Operación | Método DAO | Sentencia SQL |
|---|---|---|
| Inserción | `create(Product)` | `INSERT INTO products ...` (recupera el id generado) |
| Consulta | `findById`, `findAll`, `findByText` | `SELECT ... WHERE id = ?` / `LIKE ?` |
| Actualización | `update(Product)` | `UPDATE products SET ... WHERE id = ?` |
| Eliminación | `delete(Long)` | `DELETE FROM products WHERE id = ?` |

Todas las consultas usan `PreparedStatement` con parámetros para evitar inyección SQL y
`try-with-resources` para cerrar la conexión.

## Estándares de codificación aplicados

Se siguen los estándares definidos en la evidencia GA7-220501096-AA1-EV02:

- **Paquetes:** minúsculas con el dominio invertido: `com.caferoes.jdbc.dao.impl`.
- **Clases:** PascalCase con sufijo según la capa: `ProductDao`, `ProductDaoImpl`, `ProductServiceImpl`, `ProductNotFoundException`.
- **Métodos:** camelCase iniciando con verbo: `createProduct`, `findById`, `updateProduct`, `deleteProduct`, `validateProduct`.
- **Variables y atributos:** camelCase descriptivo: `unitPrice`, `stockQuantity`; booleanos con `is/has`: `isActive`, `hasLowStock()`.
- **Constantes:** UPPER_SNAKE_CASE: `MIN_STOCK_ALERT`, `SQL_INSERT`, `ALLOWED_PRESENTATIONS`.
- **Base de datos:** tablas y columnas en snake_case: `products`, `unit_price`, `stock_quantity`.
- Código en inglés, comentarios y Javadoc en español, indentación de 4 espacios.

## Cómo ejecutarlo

1. Crear la base de datos en MySQL:
   ```bash
   mysql -u root -p < sql/schema.sql
   ```
2. Configurar la conexión con variables de entorno (o editar `src/main/resources/db.properties`):
   ```bash
   # Windows PowerShell
   $env:DB_URL="jdbc:mysql://localhost:3306/cafe_roes"
   $env:DB_USER="root"
   $env:DB_PASSWORD="tu_clave"
   ```
3. Compilar, ejecutar las pruebas y abrir el menú:
   ```bash
   mvn clean test
   mvn exec:java
   ```

## Pruebas

- `ProductServiceImplTest`: 10 pruebas unitarias de las reglas de negocio (no necesitan base de datos).
- `ProductDaoImplIntegrationTest`: recorre el CRUD completo contra MySQL. Si la base de datos no está disponible, la prueba se omite.

Resultado: **11 pruebas ejecutadas, 11 exitosas.**

## Ejemplo de ejecución

```
===== CAFÉ ROES - INVENTARIO DE PRODUCTOS =====
1. Listar productos
2. Buscar producto (por id o texto)
3. Registrar producto
4. Actualizar producto
5. Eliminar producto
0. Salir
Seleccione una opción: 1
#4 Café Roes Bourbon Rosado 250 g grano | Bourbon Rosado | 250 g | En grano | $38.000 | stock: 12
#5 Café Roes Bourbon Rosado 500 g grano | Bourbon Rosado | 500 g | En grano | $72.000 | stock: 4  <- inventario bajo
#1 Café Roes Castillo 250 g grano | Castillo | 250 g | En grano | $28.000 | stock: 40
#2 Café Roes Castillo 500 g molido | Castillo | 500 g | Molido | $52.000 | stock: 25
#3 Café Roes Catimor 250 g molido | Catimor | 250 g | Molido | $27.000 | stock: 30
Total: 5 producto(s)
```
