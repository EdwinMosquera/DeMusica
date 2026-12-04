# Migración de Oracle a MySQL — DeMusica

Este proyecto fue migrado de **Oracle XE** a **MySQL 8** para su despliegue en producción.

## Qué se cambió

1. **`pom.xml`** — Se reemplazó el driver `ojdbc8` (Oracle) por `mysql-connector-j`
   (la versión la gestiona Spring Boot 3.3.4 automáticamente).

2. **`application.properties`** — Nueva conexión MySQL, dialecto `MySQLDialect`,
   `ddl-auto=update` (crea las tablas en el primer arranque) y carga de datos
   semilla (`data.sql`). Las credenciales ahora se leen de variables de entorno
   (`DB_URL`, `DB_USER`, `DB_PASSWORD`) con valores por defecto para desarrollo.

3. **Entidades (17 clases)** — La generación de IDs pasó de secuencias de Oracle
   (`GenerationType.SEQUENCE` + `@SequenceGenerator`) a `GenerationType.IDENTITY`,
   que MySQL implementa con columnas `AUTO_INCREMENT`.

4. **`InventarioRepository`** — La consulta nativa de Oracle
   `SELECT PKG_VENTAS.FN_STOCK_DISPONIBLE(:id) FROM DUAL` se reemplazó por JPQL
   portable (suma del stock activo).

5. **`PedidoService`** — El checkout ya **no** usa el procedimiento PL/SQL
   `PKG_VENTAS.SP_CREAR_PEDIDO_COMPLETO`. Ahora la lógica está en Java puro,
   transaccional y portable a cualquier base de datos. Además se corrigió el
   error que creaba **pedidos y facturas duplicados** al llamar el procedimiento
   dentro de un bucle: ahora se crea **un solo pedido y una sola factura** para
   todo el carrito, con un detalle por cada producto. El IVA sigue calculándose
   al 19% con la convención "IVA ya incluido" (subtotal = total / 1.19).

6. **`data.sql`** (nuevo) — Siembra las tablas de catálogo (roles y estados) que
   la aplicación necesita para funcionar.

## Pasos para lanzar

### 1. Instalar y preparar MySQL

Con MySQL 8 instalado, ejecuta como root:

```sql
CREATE DATABASE demusica CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'us_demusica'@'%' IDENTIFIED BY 'PPI_98765';
GRANT ALL PRIVILEGES ON demusica.* TO 'us_demusica'@'%';
FLUSH PRIVILEGES;
```

### 2. Arrancar la aplicación

```bash
mvn spring-boot:run
```

En el primer arranque, Hibernate crea las tablas, `data.sql` siembra los
catálogos y el `CommandLineRunner` crea el administrador y el empleado SISTEMA.

- Admin: `admin@demusica.com` / `Admin2026`
- App: http://localhost:8080

### 3. Para producción

- Define las credenciales por variables de entorno en el servidor en lugar de
  dejar los valores por defecto:

  ```bash
  export DB_URL="jdbc:mysql://TU_HOST:3306/demusica?useSSL=true&serverTimezone=America/Bogota&characterEncoding=UTF-8"
  export DB_USER="us_demusica"
  export DB_PASSWORD="UNA_CLAVE_FUERTE"
  ```

- Cambia la contraseña del administrador inicial en `AuthController`.

- Una vez creado el esquema y verificado, cambia
  `spring.jpa.hibernate.ddl-auto=update` a `validate` para que Hibernate no
  modifique la estructura en cada arranque.

- Empaqueta con `mvn clean package` y ejecuta el `.jar` resultante:
  `java -jar target/demusica-tienda-1.0.0.jar`.

## Notas

- Si ya tienes datos en Oracle que quieres conservar, deberás exportarlos y
  adaptarlos al nuevo esquema (los nombres de tablas y columnas se mantienen
  idénticos, solo cambian los tipos y la generación de IDs).
- Los nombres de tablas y columnas no cambiaron, así que reportes, plantillas
  y consultas siguen igual.
