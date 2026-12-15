CREATE DATABASE techstore_db CHARACTER SET utf8mb4;
USE techstore_db;

CREATE TABLE tipo_usuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(20) NOT NULL UNIQUE,
    estado TINYINT(1) NOT NULL DEFAULT 1
);

CREATE TABLE tipo_movimiento (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(20) NOT NULL UNIQUE,
    estado TINYINT(1) NOT NULL DEFAULT 1
);

CREATE TABLE usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_tipo_usuario INT NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nombre_completo VARCHAR(100) NOT NULL,
    estado TINYINT(1) NOT NULL DEFAULT 1,
    FOREIGN KEY (id_tipo_usuario) REFERENCES tipo_usuario(id)
);

CREATE TABLE categorias (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    estado TINYINT(1) NOT NULL DEFAULT 1
);

CREATE TABLE proveedores (
    id INT AUTO_INCREMENT PRIMARY KEY,
    ruc VARCHAR(11) NOT NULL UNIQUE,
    razon_social VARCHAR(150) NOT NULL,
    telefono VARCHAR(20),
    estado TINYINT(1) NOT NULL DEFAULT 1
);

-- id_usuario: usuario con el que el cliente inicia sesión en la tienda
CREATE TABLE clientes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NULL UNIQUE,
    dni_ruc VARCHAR(11) NOT NULL UNIQUE,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100),
    telefono VARCHAR(20),
    estado TINYINT(1) NOT NULL DEFAULT 1,
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id)
);

-- descripcion e imagen_url se muestran en el catálogo y el detalle
CREATE TABLE productos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_categoria INT NOT NULL,
    id_proveedor INT NOT NULL,
    codigo_sku VARCHAR(50) UNIQUE NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    descripcion VARCHAR(500) NULL,
    imagen_url VARCHAR(300) NULL,
    precio_compra DECIMAL(10,2) NOT NULL,
    precio_venta DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    stock_minimo INT NOT NULL DEFAULT 5,
    estado TINYINT(1) NOT NULL DEFAULT 1,
    FOREIGN KEY (id_categoria) REFERENCES categorias(id),
    FOREIGN KEY (id_proveedor) REFERENCES proveedores(id)
);

CREATE TABLE compras (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_proveedor INT NOT NULL,
    id_usuario INT NOT NULL,
    tipo_comprobante VARCHAR(20) DEFAULT 'FACTURA',
    numero_comprobante VARCHAR(20) NOT NULL,
    fecha DATE NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    igv DECIMAL(10,2) NOT NULL,
    total DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (id_proveedor) REFERENCES proveedores(id),
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id)
);

CREATE TABLE detalle_compra (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_compra INT NOT NULL,
    id_producto INT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (id_compra) REFERENCES compras(id) ON DELETE CASCADE,
    FOREIGN KEY (id_producto) REFERENCES productos(id)
);

CREATE TABLE ventas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente INT NOT NULL,
    id_usuario INT NOT NULL,
    tipo_comprobante VARCHAR(20) DEFAULT 'BOLETA',
    numero_comprobante VARCHAR(20) NOT NULL,
    fecha DATE NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    igv DECIMAL(10,2) NOT NULL,
    total DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (id_cliente) REFERENCES clientes(id),
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id)
);

CREATE TABLE detalle_venta (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_venta INT NOT NULL,
    id_producto INT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (id_venta) REFERENCES ventas(id) ON DELETE CASCADE,
    FOREIGN KEY (id_producto) REFERENCES productos(id)
);

-- Pedidos: lo que arma el cliente antes de pagar.
-- Al pagar se crea la venta y se enlaza en id_venta.
CREATE TABLE pedidos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente INT NOT NULL,
    fecha DATETIME NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    igv DECIMAL(10,2) NOT NULL,
    total DECIMAL(10,2) NOT NULL,
    estado_pedido VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    metodo_pago VARCHAR(30) NOT NULL,
    direccion_envio VARCHAR(200) NOT NULL,
    id_venta INT NULL,
    FOREIGN KEY (id_cliente) REFERENCES clientes(id),
    FOREIGN KEY (id_venta) REFERENCES ventas(id)
);

CREATE TABLE detalle_pedido (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_pedido INT NOT NULL,
    id_producto INT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (id_pedido) REFERENCES pedidos(id) ON DELETE CASCADE,
    FOREIGN KEY (id_producto) REFERENCES productos(id)
);

CREATE TABLE kardex (
    id INT AUTO_INCREMENT PRIMARY KEY,
    id_producto INT NOT NULL,
    id_usuario INT NOT NULL,
    id_tipo_movimiento INT NOT NULL,
    fecha DATE NOT NULL,
    origen VARCHAR(50) NOT NULL,
    documento_ref VARCHAR(50),
    cantidad INT NOT NULL,
    stock_anterior INT NOT NULL,
    stock_actual INT NOT NULL,
    id_compra INT NULL,
    id_venta INT NULL,
    FOREIGN KEY (id_producto) REFERENCES productos(id),
    FOREIGN KEY (id_usuario) REFERENCES usuarios(id),
    FOREIGN KEY (id_tipo_movimiento) REFERENCES tipo_movimiento(id),
    FOREIGN KEY (id_compra) REFERENCES compras(id),
    FOREIGN KEY (id_venta) REFERENCES ventas(id)
);

CREATE VIEW vista_kardex AS
SELECT
    k.id,
    p.nombre AS producto,
    p.codigo_sku,
    k.fecha,
    tm.nombre AS tipo_movimiento,
    k.origen,
    k.documento_ref,
    k.cantidad,
    k.stock_anterior,
    k.stock_actual,
    u.nombre_completo AS usuario_responsable
FROM kardex k
INNER JOIN productos p ON k.id_producto = p.id
INNER JOIN usuarios u ON k.id_usuario = u.id
INNER JOIN tipo_movimiento tm ON k.id_tipo_movimiento = tm.id;

-- DATOS INICIALES

INSERT INTO tipo_usuario (nombre) VALUES
('ADMIN'),
('CLIENTE');

INSERT INTO tipo_movimiento (nombre) VALUES
('ENTRADA'),
('SALIDA');

INSERT INTO usuarios (id_tipo_usuario, username, password, nombre_completo) VALUES
(1, 'admin', '$2a$10$dx6bFJRO9p2NWqTV6k6lGOUDq8ic0frQ67eCdWRSL9i3fCs0eiF3y', 'Administrador del Sistema'), -- contraseña: admin123
(2, 'cliente', '$2a$10$4.ZI1VnpQ5B3KCH.O4ciCeL2V5Rm.NayQnNB6o3eswFSECFt5GyZu', 'Juan Carlos Perez Gomez'); -- contraseña: cliente123

INSERT INTO categorias (nombre) VALUES
('Laptops y Computadoras'),
('Periféricos y Accesorios'),
('Software y Licencias');

INSERT INTO proveedores (ruc, razon_social, telefono) VALUES
('20123456789', 'Importaciones Tech S.A.C.', '987654321'),
('20987654321', 'Software Solutions Perú', '912345678'),
('20456789123', 'Distribuidora de Hardware EIRL', '955444333');

-- El cliente 1 está enlazado al usuario "cliente" (id 2) para poder iniciar sesión
INSERT INTO clientes (id_usuario, dni_ruc, nombres, apellidos, telefono) VALUES
(2, '12345678', 'Juan Carlos', 'Perez Gomez', '999888777'),
(NULL, '87654321', 'Maria', 'Lopez Diaz', '911222333'),
(NULL, '20111222333', 'Inversiones Alpha S.A.C.', 'Contacto Empresa', '555444333');

INSERT INTO productos (id_categoria, id_proveedor, codigo_sku, nombre, tipo, descripcion, precio_compra, precio_venta, stock, stock_minimo, estado) VALUES
(1, 1, 'LAP-001', 'Laptop Dell XPS 15', 'FISICO', 'Laptop de alto rendimiento para trabajo y diseño.', 3500.00, 4500.00, 10, 2, 1),
(1, 1, 'LAP-002', 'Laptop HP Pavilion 14', 'FISICO', NULL, 2500.00, 3200.00, 15, 3, 1),
(1, 3, 'LAP-003', 'MacBook Air M2', 'FISICO', NULL, 4200.00, 5200.00, 5, 2, 1),
(2, 1, 'PER-001', 'Mouse Logitech MX Master 3', 'FISICO', NULL, 200.00, 350.00, 50, 10, 1),
(2, 1, 'PER-002', 'Teclado Mecánico Razer', 'FISICO', NULL, 250.00, 400.00, 30, 5, 1),
(2, 3, 'PER-003', 'Monitor LG 27 UltraGear', 'FISICO', NULL, 800.00, 1200.00, 20, 5, 1),
(2, 3, 'PER-004', 'Audífonos HyperX Cloud II', 'FISICO', NULL, 150.00, 250.00, 40, 10, 1),
(3, 2, 'SOF-001', 'Licencia Windows 11 Pro', 'SOFTWARE', NULL, 150.00, 300.00, 100, 20, 1),
(3, 2, 'SOF-002', 'Microsoft Office 365 (1 año)', 'SOFTWARE', NULL, 120.00, 220.00, 80, 15, 1),
(3, 2, 'SOF-003', 'Antivirus Kaspersky (1 año)', 'SOFTWARE', NULL, 50.00, 120.00, 200, 30, 1);

INSERT INTO compras (id_proveedor, id_usuario, tipo_comprobante, numero_comprobante, fecha, subtotal, igv, total) VALUES
(1, 1, 'FACTURA', 'F001-0001', '2026-05-10', 5000.00, 900.00, 5900.00),
(2, 1, 'FACTURA', 'F002-0001', '2026-05-11', 1000.00, 180.00, 1180.00);

INSERT INTO detalle_compra (id_compra, id_producto, cantidad, precio_unitario, subtotal) VALUES
(1, 2, 2, 2500.00, 5000.00),
(2, 8, 10, 100.00, 1000.00);

-- Ventas de ejemplo registradas por el admin (id_usuario = 1)
INSERT INTO ventas (id_cliente, id_usuario, tipo_comprobante, numero_comprobante, fecha, subtotal, igv, total) VALUES
(1, 1, 'BOLETA', 'B001-0001', '2026-05-12', 350.00, 63.00, 413.00),
(3, 1, 'FACTURA', 'F001-0001', '2026-05-12', 4500.00, 810.00, 5310.00);

INSERT INTO detalle_venta (id_venta, id_producto, cantidad, precio_unitario, subtotal) VALUES
(1, 4, 1, 350.00, 350.00),
(2, 1, 1, 4500.00, 4500.00);

-- tipo_movimiento: 1 = ENTRADA, 2 = SALIDA
INSERT INTO kardex (id_producto, id_usuario, id_tipo_movimiento, fecha, origen, documento_ref, cantidad, stock_anterior, stock_actual, id_compra, id_venta) VALUES
(2, 1, 1, '2026-05-10', 'COMPRA', 'F001-0001', 2, 13, 15, 1, NULL),
(8, 1, 1, '2026-05-11', 'COMPRA', 'F002-0001', 10, 90, 100, 2, NULL),
(4, 1, 2, '2026-05-12', 'VENTA', 'B001-0001', 1, 51, 50, NULL, 1),
(1, 1, 2, '2026-05-12', 'VENTA', 'F001-0001', 1, 11, 10, NULL, 2);



select * from usuarios;



