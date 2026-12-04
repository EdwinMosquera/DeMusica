-- ============================================================
-- DATOS SEMILLA — DeMusica (MySQL)
-- Se ejecuta despues de que Hibernate crea las tablas
-- (spring.jpa.defer-datasource-initialization=true).
-- INSERT IGNORE = idempotente: no falla si la fila ya existe.
-- ============================================================

-- Roles (el registro de clientes usa el rol id 3 = CLIENTE)
INSERT IGNORE INTO roles (id_rol, nombre_rol) VALUES
  (1, 'ADMINISTRADOR'),
  (2, 'EMPLEADO'),
  (3, 'CLIENTE');

-- Estados de pedido (el checkout busca 'PENDIENTE')
INSERT IGNORE INTO estados_pedido (id_estado_epd, nombre_epd) VALUES
  (1, 'Pendiente'),
  (2, 'Procesando'),
  (3, 'Enviado'),
  (4, 'Entregado'),
  (5, 'Cancelado');

-- Estados de producto
INSERT IGNORE INTO estados_producto (id_estado_epr, nombre_epr) VALUES
  (1, 'Disponible'),
  (2, 'Agotado'),
  (3, 'Descontinuado');

-- Estados de compra
INSERT IGNORE INTO estados_compra (id_estado_ecom, nombre_ecom) VALUES
  (1, 'Pendiente'),
  (2, 'Recibida'),
  (3, 'Cancelada');