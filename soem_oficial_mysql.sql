-- =====================================================================
-- SOEM Oficial - Base de datos desde cero para MySQL 8 (y MariaDB / XAMPP)
-- Misma estructura y datos de soem_oficial_actualizada.sql, MAS los 11 productos con foto
-- de agregar_productos_con_imagen.sql (asi se usan TODAS las fotos del proyecto):
--   15 tablas, 2 categorias, 7 subcategorias, 90 productos, 8 colores,
--   7 tallas, 2 roles (Admin y Cliente), 4 permisos, 10 tipos de documento.
-- NO incluye usuarios: registrate en http://localhost:8080/register y hazte admin con:
--   UPDATE Usuario SET Roles_id_rol = 1 WHERE correo = 'tu-correo@dominio.com';
--
-- COMO EJECUTARLO
--   MySQL Workbench: File > Open SQL Script > este archivo > rayo (Execute).
--   phpMyAdmin (XAMPP): pestaña Importar > este archivo > Continuar.
--   Consola: mysql -u root -p -P 3306 < soem_oficial_mysql.sql
--
-- PUERTO: el MySQL de XAMPP usa el puerto 3306 y el proyecto SOEM_actualizado ya esta
-- configurado con ese puerto (application.properties). En Workbench/phpMyAdmin
-- ejecutalo en la conexion de ese MySQL (localhost:3306).
--
-- OJO: borra la base soem_oficial si ya existe y la crea de nuevo.
-- =====================================================================
DROP DATABASE IF EXISTS soem_oficial;
CREATE DATABASE soem_oficial CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE soem_oficial;
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ===================== TABLAS (en orden de dependencias) =====================

CREATE TABLE `Categoria` (
  `id_categoria` int unsigned NOT NULL AUTO_INCREMENT,
  `nombre_categoria` varchar(100) NOT NULL,
  `descripcion` text DEFAULT NULL,
  `imagen_url` varchar(500) DEFAULT NULL,
  `estado` enum('Activo','Inactivo') NOT NULL DEFAULT 'Activo',
  PRIMARY KEY (`id_categoria`),
  UNIQUE KEY `uq_categoria` (`nombre_categoria`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `SubCategoria` (
  `id_subcategoria` int unsigned NOT NULL AUTO_INCREMENT,
  `nombre_subcategoria` varchar(100) NOT NULL,
  `descripcion` text DEFAULT NULL,
  `Categoria_id_categoria` int unsigned NOT NULL,
  `estado` enum('Activo','Inactivo') NOT NULL DEFAULT 'Activo',
  PRIMARY KEY (`id_subcategoria`),
  UNIQUE KEY `uq_subcategoria_categoria` (`nombre_subcategoria`,`Categoria_id_categoria`),
  KEY `fk_subcategoria_categoria` (`Categoria_id_categoria`),
  CONSTRAINT `fk_subcategoria_categoria` FOREIGN KEY (`Categoria_id_categoria`) REFERENCES `Categoria` (`id_categoria`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `Colores` (
  `id_color` int unsigned NOT NULL AUTO_INCREMENT,
  `nombre_color` varchar(50) NOT NULL,
  `codigo_hexadecimal` char(7) NOT NULL,
  PRIMARY KEY (`id_color`),
  UNIQUE KEY `uq_color_nombre` (`nombre_color`),
  UNIQUE KEY `uq_color_hex` (`codigo_hexadecimal`),
  CONSTRAINT `chk_color_hex` CHECK (`codigo_hexadecimal` regexp '^#[0-9A-Fa-f]{6}$')
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `Talla` (
  `id_talla` int unsigned NOT NULL AUTO_INCREMENT,
  `nombre_talla` varchar(20) NOT NULL,
  PRIMARY KEY (`id_talla`),
  UNIQUE KEY `uq_talla` (`nombre_talla`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `Unidad` (
  `id_unidad` int unsigned NOT NULL AUTO_INCREMENT,
  `nombre_unidad` varchar(50) NOT NULL,
  PRIMARY KEY (`id_unidad`),
  UNIQUE KEY `uq_unidad` (`nombre_unidad`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `TipoDocumento` (
  `idTipoDocumento` int unsigned NOT NULL AUTO_INCREMENT,
  `nombre_tipo` varchar(100) NOT NULL,
  `descripcion` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`idTipoDocumento`),
  UNIQUE KEY `uq_tipo_documento` (`nombre_tipo`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `Roles` (
  `id_rol` int unsigned NOT NULL AUTO_INCREMENT,
  `nombre_rol` varchar(60) NOT NULL,
  `descripcion` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id_rol`),
  UNIQUE KEY `uq_rol` (`nombre_rol`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `Permisos` (
  `id_permiso` int unsigned NOT NULL AUTO_INCREMENT,
  `nombre_permiso` varchar(100) NOT NULL,
  `descripcion` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id_permiso`),
  UNIQUE KEY `uq_permiso` (`nombre_permiso`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `Roles_Has_Permisos` (
  `Roles_id_rol` int unsigned NOT NULL,
  `Permisos_id_permiso` int unsigned NOT NULL,
  PRIMARY KEY (`Roles_id_rol`,`Permisos_id_permiso`),
  KEY `fk_rol_permiso_permiso` (`Permisos_id_permiso`),
  CONSTRAINT `fk_rol_permiso_permiso` FOREIGN KEY (`Permisos_id_permiso`) REFERENCES `Permisos` (`id_permiso`) ON DELETE CASCADE,
  CONSTRAINT `fk_rol_permiso_rol` FOREIGN KEY (`Roles_id_rol`) REFERENCES `Roles` (`id_rol`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `Configuracion_Sitio` (
  `id_config` tinyint unsigned NOT NULL DEFAULT 1,
  `nombre_tienda` varchar(255) NOT NULL DEFAULT 'SOEM Oficial',
  `logo_url` varchar(500) DEFAULT NULL,
  `favicon_url` varchar(500) DEFAULT NULL,
  `color_primario` char(7) NOT NULL DEFAULT '#000000',
  `color_secundario` char(7) NOT NULL DEFAULT '#FFFFFF',
  `color_acento` char(7) NOT NULL DEFAULT '#C9A24D',
  `contacto_whatsapp` varchar(20) NOT NULL DEFAULT '3150846031',
  `contacto_email` varchar(150) DEFAULT NULL,
  `descripcion_tienda` text DEFAULT NULL,
  PRIMARY KEY (`id_config`),
  CONSTRAINT `chk_config_unica` CHECK (`id_config` = 1)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `Usuario` (
  `id_Usuario` int unsigned NOT NULL AUTO_INCREMENT,
  `Nombre_Usuario` varchar(100) NOT NULL,
  `Apellido_Usuario` varchar(100) NOT NULL,
  `Numero_Documento` varchar(20) NOT NULL,
  `Telefono` varchar(20) DEFAULT NULL,
  `correo` varchar(150) NOT NULL,
  `Contrasena` varchar(255) NOT NULL COMMENT 'Hash PBKDF2, nunca texto plano',
  `Direccion` varchar(255) DEFAULT NULL,
  `Fecha_nacimiento` date DEFAULT NULL,
  `Fecha_vencimiento` date DEFAULT NULL,
  `Autorizacion_datos` enum('Si','No') NOT NULL DEFAULT 'No',
  `Roles_id_rol` int unsigned NOT NULL DEFAULT 2,
  `TipoDocumento_idTipoDocumento` int unsigned NOT NULL DEFAULT 1,
  `fecha_registro` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `fecha_actualizacion` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_Usuario`),
  UNIQUE KEY `uq_usuario_documento` (`Numero_Documento`),
  UNIQUE KEY `uq_usuario_correo` (`correo`),
  KEY `ix_usuario_rol` (`Roles_id_rol`),
  KEY `fk_usuario_documento` (`TipoDocumento_idTipoDocumento`),
  CONSTRAINT `fk_usuario_documento` FOREIGN KEY (`TipoDocumento_idTipoDocumento`) REFERENCES `TipoDocumento` (`idTipoDocumento`),
  CONSTRAINT `fk_usuario_rol` FOREIGN KEY (`Roles_id_rol`) REFERENCES `Roles` (`id_rol`),
  CONSTRAINT `chk_usuario_correo` CHECK (`correo` regexp '^[^[:space:]@]+@[^[:space:]@]+\\.[^[:space:]@]+$'),
  CONSTRAINT `chk_usuario_nombres` CHECK (char_length(trim(`Nombre_Usuario`)) >= 2 and char_length(trim(`Apellido_Usuario`)) >= 2)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `Producto` (
  `id_producto` int unsigned NOT NULL AUTO_INCREMENT,
  `nombre_producto` varchar(255) NOT NULL,
  `descripcion` text NOT NULL,
  `precio_producto` decimal(12,2) NOT NULL,
  `precio_oferta` decimal(12,2) DEFAULT NULL,
  `cantidad_stock` int NOT NULL DEFAULT 0,
  `imagen_principal` varchar(500) DEFAULT NULL,
  `Categoria_id_categoria` int unsigned NOT NULL,
  `SubCategoria_id_subcategoria` int unsigned DEFAULT NULL,
  `estado` enum('Activo','Inactivo') NOT NULL DEFAULT 'Activo',
  `fecha_creacion` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `fecha_actualizacion` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `fecha_inicio_oferta` datetime DEFAULT NULL,
  `fecha_fin_oferta` datetime DEFAULT NULL,
  PRIMARY KEY (`id_producto`),
  KEY `ix_producto_categoria` (`Categoria_id_categoria`),
  KEY `ix_producto_estado` (`estado`),
  KEY `fk_producto_subcategoria` (`SubCategoria_id_subcategoria`),
  CONSTRAINT `fk_producto_categoria` FOREIGN KEY (`Categoria_id_categoria`) REFERENCES `Categoria` (`id_categoria`),
  CONSTRAINT `fk_producto_subcategoria` FOREIGN KEY (`SubCategoria_id_subcategoria`) REFERENCES `SubCategoria` (`id_subcategoria`) ON DELETE SET NULL,
  CONSTRAINT `chk_producto_nombre` CHECK (char_length(trim(`nombre_producto`)) >= 3),
  CONSTRAINT `chk_producto_precio` CHECK (`precio_producto` > 0),
  CONSTRAINT `chk_producto_oferta` CHECK (`precio_oferta` is null or `precio_oferta` > 0 and `precio_oferta` < `precio_producto`),
  CONSTRAINT `chk_producto_stock` CHECK (`cantidad_stock` >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `Productos_Has_Colores` (
  `Producto_id_producto` int unsigned NOT NULL,
  `Colores_id_color` int unsigned NOT NULL,
  `Talla_id_talla` int unsigned NOT NULL,
  `cantidad_disponible` int NOT NULL DEFAULT 0,
  PRIMARY KEY (`Producto_id_producto`,`Colores_id_color`,`Talla_id_talla`),
  KEY `fk_variante_color` (`Colores_id_color`),
  KEY `fk_variante_talla` (`Talla_id_talla`),
  CONSTRAINT `fk_variante_color` FOREIGN KEY (`Colores_id_color`) REFERENCES `Colores` (`id_color`),
  CONSTRAINT `fk_variante_producto` FOREIGN KEY (`Producto_id_producto`) REFERENCES `Producto` (`id_producto`) ON DELETE CASCADE,
  CONSTRAINT `fk_variante_talla` FOREIGN KEY (`Talla_id_talla`) REFERENCES `Talla` (`id_talla`),
  CONSTRAINT `chk_variante_stock` CHECK (`cantidad_disponible` >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `Lista_Deseos` (
  `id_deseo` int unsigned NOT NULL AUTO_INCREMENT,
  `Usuario_id_usuario` int unsigned NOT NULL,
  `Producto_id_producto` int unsigned NOT NULL,
  `fecha_agregado` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_deseo`),
  UNIQUE KEY `uq_deseo_usuario_producto` (`Usuario_id_usuario`,`Producto_id_producto`),
  KEY `fk_deseo_producto` (`Producto_id_producto`),
  CONSTRAINT `fk_deseo_producto` FOREIGN KEY (`Producto_id_producto`) REFERENCES `Producto` (`id_producto`) ON DELETE CASCADE,
  CONSTRAINT `fk_deseo_usuario` FOREIGN KEY (`Usuario_id_usuario`) REFERENCES `Usuario` (`id_Usuario`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `Recuperacion_Contrasena` (
  `id_recuperacion` int unsigned NOT NULL AUTO_INCREMENT,
  `Usuario_id_Usuario` int unsigned NOT NULL,
  `token_hash` char(64) NOT NULL,
  `fecha_expira` datetime NOT NULL,
  `usado` BOOLEAN NOT NULL DEFAULT 0,
  `fecha_creacion` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id_recuperacion`),
  UNIQUE KEY `uq_recuperacion_token` (`token_hash`),
  KEY `ix_recuperacion_usuario` (`Usuario_id_Usuario`),
  CONSTRAINT `fk_recuperacion_usuario` FOREIGN KEY (`Usuario_id_Usuario`) REFERENCES `Usuario` (`id_Usuario`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- ===================== DATOS =====================

-- Categoria (2 filas)
INSERT INTO `Categoria` VALUES (1,'Hombres','Moda masculina',NULL,'Activo');
INSERT INTO `Categoria` VALUES (2,'Mujeres','Moda femenina',NULL,'Activo');

-- SubCategoria (7 filas)
INSERT INTO `SubCategoria` VALUES (1,'Pantalones',NULL,1,'Activo');
INSERT INTO `SubCategoria` VALUES (2,'Camisas',NULL,1,'Activo');
INSERT INTO `SubCategoria` VALUES (3,'Chaquetas',NULL,1,'Activo');
INSERT INTO `SubCategoria` VALUES (4,'Pantalones',NULL,2,'Activo');
INSERT INTO `SubCategoria` VALUES (5,'Blusas',NULL,2,'Activo');
INSERT INTO `SubCategoria` VALUES (6,'Tops',NULL,2,'Activo');
-- Subcategoria creada por agregar_productos_con_imagen.sql
INSERT INTO `SubCategoria` VALUES (7,'Busos',NULL,1,'Activo');

-- Colores (8 filas)
INSERT INTO `Colores` VALUES (1,'Negro','#000000');
INSERT INTO `Colores` VALUES (2,'Blanco','#FFFFFF');
INSERT INTO `Colores` VALUES (3,'Dorado','#C9A24D');
INSERT INTO `Colores` VALUES (4,'Azul','#1D4ED8');
INSERT INTO `Colores` VALUES (5,'Rosado','#EC4899');
INSERT INTO `Colores` VALUES (6,'Gris','#9CA3AF');
INSERT INTO `Colores` VALUES (7,'Beige','#E8DCC4');
INSERT INTO `Colores` VALUES (8,'Amarillo','#FACC15');

-- Talla (7 filas)
INSERT INTO `Talla` VALUES (4,'L');
INSERT INTO `Talla` VALUES (3,'M');
INSERT INTO `Talla` VALUES (2,'S');
INSERT INTO `Talla` VALUES (7,'Única');
INSERT INTO `Talla` VALUES (5,'XL');
INSERT INTO `Talla` VALUES (1,'XS');
INSERT INTO `Talla` VALUES (6,'XXL');

-- Unidad (3 filas)
INSERT INTO `Unidad` VALUES (3,'Conjunto');
INSERT INTO `Unidad` VALUES (2,'Par');
INSERT INTO `Unidad` VALUES (1,'Unidad');

-- TipoDocumento (10 filas)
INSERT INTO `TipoDocumento` VALUES (1,'Cédula de Ciudadanía','CC');
INSERT INTO `TipoDocumento` VALUES (2,'Tarjeta de Identidad','TI');
INSERT INTO `TipoDocumento` VALUES (3,'Cédula de Extranjería','CE');
INSERT INTO `TipoDocumento` VALUES (4,'Pasaporte','PP');
INSERT INTO `TipoDocumento` VALUES (5,'Registro Civil','RC');
INSERT INTO `TipoDocumento` VALUES (6,'NIT','NIT');
INSERT INTO `TipoDocumento` VALUES (7,'Permiso por Protección Temporal','PPT');
INSERT INTO `TipoDocumento` VALUES (8,'Permiso Especial de Permanencia','PEP');
INSERT INTO `TipoDocumento` VALUES (9,'Documento de Identificación Extranjero','DIE');
INSERT INTO `TipoDocumento` VALUES (10,'Carné Diplomático','CD');

-- Roles (2 filas)
INSERT INTO `Roles` VALUES (1,'Admin','Control total');
INSERT INTO `Roles` VALUES (2,'Cliente','Comprador de la tienda');

-- Permisos (4 filas)
INSERT INTO `Permisos` VALUES (1,'Gestionar productos','Crear y editar productos');
INSERT INTO `Permisos` VALUES (2,'Gestionar categorías','Crear y editar categorías');
INSERT INTO `Permisos` VALUES (4,'Gestionar configuración','Identidad visual');
INSERT INTO `Permisos` VALUES (5,'Gestionar usuarios','Ver clientes y crear cuentas de personal');

-- Roles_Has_Permisos (4 filas)
INSERT INTO `Roles_Has_Permisos` VALUES (1,1);
INSERT INTO `Roles_Has_Permisos` VALUES (1,2);
INSERT INTO `Roles_Has_Permisos` VALUES (1,4);
INSERT INTO `Roles_Has_Permisos` VALUES (1,5);

-- Configuracion_Sitio (1 filas)
INSERT INTO `Configuracion_Sitio` VALUES (1,'SOEM Oficial',NULL,NULL,'#000000','#FFFFFF','#0A0A0A','3150846031','info@soemoficial.com','Moda para toda la familia.');

-- Producto (90 filas)
INSERT INTO `Producto` VALUES (1,'Pantalón clásico negro','Pantalón de vestir de corte moderno.',89999.00,69999.00,50,NULL,1,1,'Inactivo','2026-09-04 14:55:58','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (2,'Camisa blanca manga corta','Camisa casual cómoda y versátil.',49999.00,NULL,100,NULL,1,2,'Inactivo','2026-09-04 14:55:58','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (3,'Blusa elegante dorada','Blusa con acabados dorados para ocasiones especiales.',79999.00,59999.00,29,NULL,2,5,'Inactivo','2026-09-04 14:55:58','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (4,'Top deportivo','Top ligero y transpirable.',39999.00,NULL,75,NULL,2,6,'Inactivo','2026-09-04 14:55:58','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (6,'Pantalón de vestir slim gris','Pantalón de vestir corte slim en gris, ideal para oficina.',99900.00,NULL,30,NULL,1,1,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (7,'Pantalón cargo verde militar','Pantalón cargo con bolsillos laterales, tela resistente.',109900.00,NULL,25,NULL,1,1,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (8,'Pantalón chino beige','Pantalón chino clásico en beige, versátil para el día a día.',89900.00,NULL,35,NULL,1,1,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (9,'Pantalón jogger negro','Jogger negro con puños ajustados y bolsillos funcionales.',79900.00,NULL,40,NULL,1,1,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (10,'Pantalón de dril azul marino','Pantalón de dril azul marino, corte recto clásico.',94900.00,NULL,28,NULL,1,1,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (11,'Pantalón de vestir a cuadros','Pantalón de vestir con estampado de cuadros sutil.',104900.00,NULL,20,NULL,1,1,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (12,'Pantalón cargo negro','Pantalón cargo negro multibolsillo, estilo urbano.',109900.00,NULL,22,NULL,1,1,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (13,'Pantalón recto café','Pantalón recto en café, tela suave y cómoda.',89900.00,NULL,30,NULL,1,1,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (14,'Pantalón deportivo gris jaspe','Pantalón deportivo jaspeado, ideal para uso casual.',74900.00,NULL,45,NULL,1,1,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (15,'Pantalón de lino blanco','Pantalón de lino blanco, fresco y ligero para clima cálido.',99900.00,NULL,18,NULL,1,1,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (16,'Camisa de lino blanca','Camisa de lino blanca, fresca y elegante.',89900.00,NULL,30,NULL,1,2,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (17,'Camisa a cuadros franela','Camisa de franela a cuadros, cálida y casual.',79900.00,NULL,35,NULL,1,2,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (18,'Camisa oxford celeste','Camisa oxford celeste de corte clásico.',84900.00,NULL,32,NULL,1,2,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (19,'Camisa negra de gala','Camisa negra de gala, ideal para ocasiones formales.',99900.00,NULL,20,NULL,1,2,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (20,'Camisa denim azul','Camisa denim azul, resistente y con estilo urbano.',94900.00,NULL,25,NULL,1,2,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (21,'Camisa estampada tropical','Camisa manga corta con estampado tropical.',74900.00,NULL,28,NULL,1,2,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (22,'Camisa de rayas azul y blanco','Camisa de rayas clásica azul y blanco.',79900.00,NULL,30,NULL,1,2,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (23,'Camisa manga larga gris','Camisa manga larga en gris, corte moderno.',84900.00,NULL,26,NULL,1,2,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (24,'Camisa casual verde oliva','Camisa casual en verde oliva, tela liviana.',79900.00,NULL,30,NULL,1,2,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (25,'Camisa de lino beige','Camisa de lino beige, cómoda para el diario.',89900.00,NULL,24,NULL,1,2,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (26,'Vestido midi negro','Vestido midi negro de corte entallado.',129900.00,NULL,20,NULL,2,NULL,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (27,'Vestido floral verano','Vestido floral ligero, perfecto para el verano.',99900.00,NULL,25,NULL,2,NULL,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (28,'Vestido casual denim','Vestido casual en denim, estilo relajado.',109900.00,NULL,22,NULL,2,NULL,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (29,'Vestido de fiesta dorado','Vestido de fiesta dorado con brillo sutil.',159900.00,NULL,12,NULL,2,NULL,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (30,'Vestido camisero blanco','Vestido camisero blanco, versátil y elegante.',94900.00,NULL,28,NULL,2,NULL,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (31,'Vestido largo estampado','Vestido largo con estampado floral, tela fluida.',119900.00,NULL,18,NULL,2,NULL,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (32,'Vestido ajustado rojo','Vestido ajustado rojo, ideal para ocasiones especiales.',109900.00,NULL,15,NULL,2,NULL,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (33,'Vestido de punto beige','Vestido de punto beige, cálido y cómodo.',99900.00,NULL,20,NULL,2,NULL,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (34,'Vestido cruzado azul','Vestido cruzado azul, silueta favorecedora.',104900.00,NULL,18,NULL,2,NULL,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (35,'Vestido corto negro','Vestido corto negro básico, para cualquier ocasión.',89900.00,NULL,30,NULL,2,NULL,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (36,'Gabán largo negro','Gabán largo negro de paño, corte elegante.',219900.00,NULL,12,NULL,1,3,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (37,'Gabán de paño gris','Gabán de paño gris, abrigo clásico de invierno.',239900.00,NULL,10,NULL,1,3,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (38,'Gabán camel clásico','Gabán camel de corte clásico y atemporal.',249900.00,NULL,8,NULL,1,3,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (39,'Gabán acolchado azul','Gabán acolchado azul, cálido y ligero.',199900.00,NULL,15,NULL,1,3,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (40,'Gabán oversize beige','Gabán oversize beige, tendencia streetwear.',229900.00,NULL,14,NULL,1,3,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (41,'Gabán cruzado negro','Gabán cruzado negro con cinturón.',259900.00,NULL,9,NULL,1,3,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (42,'Gabán de lana café','Gabán de lana café, abrigo premium de invierno.',234900.00,NULL,10,NULL,1,3,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (43,'Gabán deportivo verde militar','Gabán deportivo en verde militar, estilo urbano.',209900.00,NULL,16,NULL,1,3,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (44,'Gabán largo caqui','Gabán largo caqui, versátil para entretiempo.',219900.00,NULL,13,NULL,1,3,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (45,'Gabán con capucha gris oscuro','Gabán con capucha en gris oscuro, funcional y abrigado.',229900.00,NULL,11,NULL,1,3,'Inactivo','2026-09-09 03:27:41','2026-11-25 15:04:04',NULL,NULL);
INSERT INTO `Producto` VALUES (58,'Pantalón track gris ondas','Pantalón ancho tipo track en gris claro con franjas negras onduladas y estrella bordada.',129999.00,109999.00,30,'assets/productos/pantalon-track-gris-ondas.jpg',1,1,'Activo','2026-11-25 15:01:41','2026-11-25 15:01:41',NULL,NULL);
INSERT INTO `Producto` VALUES (59,'Pantalón crema vivos negros','Pantalón ancho color crema con vivos negros curvos y cordón ajustable.',124999.00,NULL,30,'assets/productos/pantalon-crema-vivos-negros.jpg',1,1,'Activo','2026-11-25 15:01:41','2026-11-25 15:01:41',NULL,NULL);
INSERT INTO `Producto` VALUES (60,'Pantalón azul y vinotinto héroe','Pantalón ancho azul oscuro con paneles vinotinto y negro, y escudo bordado.',134999.00,NULL,24,'assets/productos/pantalon-azul-vinotinto-heroe.jpg',1,1,'Activo','2026-11-25 15:01:41','2026-11-25 15:01:41',NULL,NULL);
INSERT INTO `Producto` VALUES (61,'Pantalón negro ángel gótico','Pantalón ancho negro con estampado gótico de ángel en blanco y rojo.',129999.00,99999.00,30,'assets/productos/pantalon-negro-angel-gotico.jpg',1,1,'Activo','2026-11-25 15:01:41','2026-11-25 15:01:41',NULL,NULL);
INSERT INTO `Producto` VALUES (62,'Jogger negro tribal gris','Jogger negro de puño ancho con estampado tribal gris en los laterales.',119999.00,NULL,30,'assets/productos/jogger-negro-tribal-gris.jpg',1,1,'Activo','2026-11-25 15:01:41','2026-11-25 15:01:41',NULL,NULL);
INSERT INTO `Producto` VALUES (63,'Pantalón negro tres rayas','Pantalón ancho negro con tres franjas blancas laterales y cordón blanco.',114999.00,94999.00,36,'assets/productos/pantalon-negro-tres-rayas.jpg',1,1,'Activo','2026-11-25 15:01:41','2026-11-25 15:01:41',NULL,NULL);
INSERT INTO `Producto` VALUES (64,'Sudadera gris estrellas rojas','Sudadera ancha gris jaspe con estrellas rojas desgastadas.',109999.00,NULL,30,'assets/productos/sudadera-gris-estrellas-rojas.jpg',1,1,'Activo','2026-11-25 15:01:41','2026-11-25 15:01:41',NULL,NULL);
INSERT INTO `Producto` VALUES (65,'Sudadera gris catedral','Sudadera ancha gris jaspe con estampado de catedral gótica en negro.',114999.00,NULL,30,'assets/productos/sudadera-gris-catedral.jpg',1,1,'Activo','2026-11-25 15:01:41','2026-11-25 15:01:41',NULL,NULL);
INSERT INTO `Producto` VALUES (66,'Sudadera gris básica','Sudadera gris jaspe de corte amplio, suave y cómoda para el día a día.',89999.00,74999.00,45,'assets/productos/sudadera-gris-basica.jpg',1,1,'Activo','2026-11-25 15:01:41','2026-11-25 15:01:41',NULL,NULL);
INSERT INTO `Producto` VALUES (67,'Camiseta negra colmillos','Camiseta oversize negra con lavado ácido y estampado de colmillos blancos.',64999.00,NULL,45,'assets/productos/camiseta-negra-colmillos.jpg',1,2,'Activo','2026-11-25 15:01:41','2026-11-25 15:01:41',NULL,NULL);
INSERT INTO `Producto` VALUES (68,'Camiseta negra metal','Camiseta oversize negra con gráfico estilo metal en blanco y gris.',69999.00,59999.00,45,'assets/productos/camiseta-negra-metal-blanco.jpg',1,2,'Activo','2026-11-25 15:01:41','2026-11-25 15:01:41',NULL,NULL);
INSERT INTO `Producto` VALUES (69,'Camiseta negra espinas','Camiseta oversize negra con estampado de corona de espinas plateada.',69999.00,NULL,45,'assets/productos/camiseta-negra-espinas.jpg',1,2,'Activo','2026-11-25 15:01:41','2026-11-25 15:01:41',NULL,NULL);
INSERT INTO `Producto` VALUES (70,'Camiseta negra araña roja','Camiseta oversize negra con lavado ácido y araña roja estampada.',64999.00,54999.00,45,'assets/productos/camiseta-negra-arana-roja.jpg',1,2,'Activo','2026-11-25 15:01:41','2026-11-25 15:01:41',NULL,NULL);
INSERT INTO `Producto` VALUES (71,'Camiseta negra logo metal','Camiseta negra de algodón con logo estilo metal en blanco.',59999.00,NULL,45,'assets/productos/camiseta-negra-logo-metal.jpg',1,2,'Activo','2026-11-25 15:01:41','2026-11-25 15:01:41',NULL,NULL);
INSERT INTO `Producto` VALUES (72,'Camiseta negra jersey','Camiseta negra tipo jersey deportivo con vivos blancos y número 69.',64999.00,NULL,45,'assets/productos/camiseta-negra-jersey-choize.jpg',1,2,'Activo','2026-11-25 15:01:41','2026-11-25 15:01:41',NULL,NULL);
INSERT INTO `Producto` VALUES (73,'Manga larga negra tribal','Camiseta manga larga negra de mangas anchas con estampado tribal blanco.',79999.00,69999.00,30,'assets/productos/manga-larga-negra-tribal.jpg',1,2,'Activo','2026-11-25 15:01:41','2026-11-25 15:01:41',NULL,NULL);
INSERT INTO `Producto` VALUES (74,'Manga larga blanca gótica','Camiseta manga larga blanca de mangas anchas con estampado gótico gris.',79999.00,NULL,30,'assets/productos/manga-larga-blanca-gotica.jpg',1,2,'Activo','2026-11-25 15:01:41','2026-11-25 15:01:41',NULL,NULL);
INSERT INTO `Producto` VALUES (75,'Chaqueta track azul rayas','Chaqueta deportiva azul oscuro con cremallera y rayas blancas en las mangas.',159999.00,139999.00,18,'assets/productos/chaqueta-track-azul-rayas.jpg',1,3,'Activo','2026-11-25 15:01:41','2026-11-29 19:15:48',NULL,NULL);
INSERT INTO `Producto` VALUES (76,'Chaqueta rompevientos azul y blanca','Chaqueta rompevientos azul con capota, paneles blancos y ajuste en puños.',179999.00,NULL,18,'assets/productos/chaqueta-rompevientos-azul-blanca.jpg',1,3,'Activo','2026-11-25 15:01:41','2026-11-29 19:15:48',NULL,NULL);
INSERT INTO `Producto` VALUES (77,'Chaqueta track azul y beige','Chaqueta deportiva azul oscuro con paneles beige y cuello alto.',169999.00,149999.00,18,'assets/productos/chaqueta-track-azul-beige.jpg',1,3,'Activo','2026-11-25 15:01:41','2026-11-25 15:01:41',NULL,NULL);
-- 11 productos con foto de agregar_productos_con_imagen.sql (ids 78-88, el hueco de tu base)
INSERT INTO `Producto` VALUES (78,'Jean negro Ángel','Jean negro de corte recto con estampado de ángel.',129999.00,109999.00,40,'assets/productos/jean-negro-angel.png',1,1,'Activo','2026-11-25 15:01:41','2026-11-25 15:01:41',NULL,NULL);
INSERT INTO `Producto` VALUES (79,'Jean negro Dragón','Jean negro con gráfico de dragón.',129999.00,NULL,40,'assets/productos/jean-negro-dragon.png',1,1,'Activo','2026-11-25 15:01:41','2026-11-25 15:01:41',NULL,NULL);
INSERT INTO `Producto` VALUES (80,'Jean negro y rojo','Jean negro con detalles en rojo.',134999.00,NULL,35,'assets/productos/jean-negro-rojo.png',1,1,'Activo','2026-11-25 15:01:41','2026-11-25 15:01:41',NULL,NULL);
INSERT INTO `Producto` VALUES (81,'Jean gris Araña','Jean gris con estampado de araña.',124999.00,99999.00,30,'assets/productos/jean-gris-arana.png',1,1,'Activo','2026-11-25 15:01:41','2026-11-25 15:01:41',NULL,NULL);
INSERT INTO `Producto` VALUES (82,'Camiseta blanca gráfica','Camiseta blanca de algodón con gráfico frontal.',59999.00,NULL,80,'assets/productos/camiseta-blanca-grafica.png',1,2,'Activo','2026-11-25 15:01:41','2026-11-25 15:01:41',NULL,NULL);
INSERT INTO `Producto` VALUES (83,'Camiseta blanca tribal','Camiseta blanca con estampado tribal.',59999.00,49999.00,80,'assets/productos/camiseta-blanca-tribal.png',1,2,'Activo','2026-11-25 15:01:41','2026-11-25 15:01:41',NULL,NULL);
INSERT INTO `Producto` VALUES (84,'Camiseta negra gráfica','Camiseta negra de algodón con gráfico frontal.',59999.00,NULL,80,'assets/productos/camiseta-negra-grafica.png',1,2,'Activo','2026-11-25 15:01:41','2026-11-25 15:01:41',NULL,NULL);
INSERT INTO `Producto` VALUES (85,'Camiseta negra print','Camiseta negra con print de alto contraste.',64999.00,NULL,70,'assets/productos/camiseta-negra-print.png',1,2,'Activo','2026-11-25 15:01:41','2026-11-25 15:01:41',NULL,NULL);
INSERT INTO `Producto` VALUES (86,'Chaqueta blanca track','Chaqueta deportiva blanca tipo track.',149999.00,129999.00,25,'assets/productos/chaqueta-blanca-track.png',1,3,'Activo','2026-11-25 15:01:41','2026-11-25 15:01:41',NULL,NULL);
INSERT INTO `Producto` VALUES (87,'Buso blanco tribal','Buso blanco con capota y estampado tribal.',109999.00,NULL,45,'assets/productos/buso-blanco-tribal.png',1,7,'Activo','2026-11-25 15:01:41','2026-11-25 15:01:41',NULL,NULL);
INSERT INTO `Producto` VALUES (88,'Buso gris anime','Buso gris con capota y gráfico anime.',109999.00,89999.00,45,'assets/productos/buso-gris-anime.png',1,7,'Activo','2026-11-25 15:01:41','2026-11-25 15:01:41',NULL,NULL);
INSERT INTO `Producto` VALUES (89,'Crop top negro fruncido','Crop top negro ajustado de manga corta con fruncido lateral.',44999.00,NULL,45,'assets/productos/mujer-crop-top-negro.jpg',2,6,'Activo','2026-11-25 15:12:51','2026-11-25 15:12:51',NULL,NULL);
INSERT INTO `Producto` VALUES (90,'Crop top blanco fruncido','Crop top blanco ajustado de manga corta con fruncido lateral.',44999.00,39999.00,45,'assets/productos/mujer-crop-top-blanco.jpg',2,6,'Activo','2026-11-25 15:12:51','2026-11-25 15:12:51',NULL,NULL);
INSERT INTO `Producto` VALUES (91,'Camiseta Brasil amarilla','Camiseta ajustada amarilla con vivos verdes, bandera y texto Brasil Rio de Janeiro.',59999.00,NULL,30,'assets/productos/mujer-camiseta-brasil.jpg',2,6,'Activo','2026-11-25 15:12:51','2026-11-25 15:12:51',NULL,NULL);
INSERT INTO `Producto` VALUES (92,'Camiseta blanca logo metal','Camiseta oversize blanca con logo estilo metal en negro.',59999.00,NULL,36,'assets/productos/mujer-camiseta-blanca-metal.jpg',2,6,'Activo','2026-11-25 15:12:51','2026-11-25 15:12:51',NULL,NULL);
INSERT INTO `Producto` VALUES (93,'Camiseta negra anime','Camiseta oversize negra con ilustración estilo anime y letras en rojo.',64999.00,54999.00,36,'assets/productos/mujer-camiseta-negra-anime.jpg',2,6,'Activo','2026-11-25 15:12:51','2026-11-25 15:12:51',NULL,NULL);
INSERT INTO `Producto` VALUES (94,'Camiseta vintage carro clásico','Camiseta oversize color hueso con estampado vintage de carro clásico.',62999.00,NULL,36,'assets/productos/mujer-camiseta-vintage-carro.jpg',2,6,'Activo','2026-11-25 15:12:51','2026-11-25 15:12:51',NULL,NULL);
INSERT INTO `Producto` VALUES (95,'Jean negro ancho','Jean negro de tiro alto y bota ancha con lavado desgastado.',119999.00,NULL,30,'assets/productos/mujer-jean-negro-ancho.jpg',2,4,'Activo','2026-11-25 15:12:51','2026-11-25 15:12:51',NULL,NULL);
INSERT INTO `Producto` VALUES (96,'Jean cargo claro','Jean ancho azul claro con bolsillos cargo y correas laterales.',139999.00,119999.00,24,'assets/productos/mujer-jean-cargo-claro.jpg',2,4,'Activo','2026-11-25 15:12:51','2026-11-25 15:12:51',NULL,NULL);
INSERT INTO `Producto` VALUES (97,'Jean estrellas deshilachado','Jean ancho gris oscuro con parches de estrella y bordes deshilachados.',144999.00,NULL,24,'assets/productos/mujer-jean-estrellas-deshilachado.jpg',2,4,'Activo','2026-11-25 15:12:51','2026-11-25 15:12:51',NULL,NULL);
INSERT INTO `Producto` VALUES (98,'Jean bota campana','Jean de tiro alto y bota campana con lavado vintage.',124999.00,104999.00,30,'assets/productos/mujer-jean-bota-campana.jpg',2,4,'Activo','2026-11-25 15:12:51','2026-11-25 15:12:51',NULL,NULL);
INSERT INTO `Producto` VALUES (99,'Jean azul ancho','Jean azul de tiro alto y pierna ancha con lavado claro.',114999.00,NULL,30,'assets/productos/mujer-jean-azul-ancho.jpg',2,4,'Activo','2026-11-25 15:12:51','2026-11-25 15:12:51',NULL,NULL);
INSERT INTO `Producto` VALUES (100,'Jean gris oscuro ancho','Jean extra ancho gris oscuro con lavado y textura desgastada.',129999.00,NULL,30,'assets/productos/mujer-jean-gris-oscuro-ancho.jpg',2,4,'Activo','2026-11-25 15:12:51','2026-11-25 15:12:51',NULL,NULL);
INSERT INTO `Producto` VALUES (101,'Jean negro balloon','Jean negro de corte balloon, amplio y redondeado en la pierna.',124999.00,109999.00,30,'assets/productos/mujer-jean-negro-balloon.jpg',2,4,'Activo','2026-11-25 15:12:51','2026-11-25 15:12:51',NULL,NULL);
INSERT INTO `Producto` VALUES (102,'Jean negro con cadena','Jean negro ancho con cadena plateada y dije de estrella.',134999.00,NULL,30,'assets/productos/mujer-jean-negro-cadena.jpg',2,4,'Activo','2026-11-25 15:12:51','2026-11-25 15:12:51',NULL,NULL);
-- 'camisa' (#143) era un producto de prueba sin foto: queda Inactivo para que no aparezca en la tienda
INSERT INTO `Producto` VALUES (143,'camisa','hombre',80000.00,NULL,3,NULL,1,2,'Inactivo','2026-11-29 19:44:22','2026-11-29 19:44:22','2026-11-29 14:43:00','2026-12-03 14:43:00');

-- Productos_Has_Colores (117 filas)
INSERT INTO `Productos_Has_Colores` VALUES (1,1,3,50);
INSERT INTO `Productos_Has_Colores` VALUES (2,2,3,100);
INSERT INTO `Productos_Has_Colores` VALUES (3,3,2,30);
INSERT INTO `Productos_Has_Colores` VALUES (4,4,3,75);
INSERT INTO `Productos_Has_Colores` VALUES (58,6,2,10);
INSERT INTO `Productos_Has_Colores` VALUES (58,6,3,10);
INSERT INTO `Productos_Has_Colores` VALUES (58,6,4,10);
INSERT INTO `Productos_Has_Colores` VALUES (59,7,2,10);
INSERT INTO `Productos_Has_Colores` VALUES (59,7,3,10);
INSERT INTO `Productos_Has_Colores` VALUES (59,7,4,10);
INSERT INTO `Productos_Has_Colores` VALUES (60,4,2,8);
INSERT INTO `Productos_Has_Colores` VALUES (60,4,3,8);
INSERT INTO `Productos_Has_Colores` VALUES (60,4,4,8);
INSERT INTO `Productos_Has_Colores` VALUES (61,1,2,10);
INSERT INTO `Productos_Has_Colores` VALUES (61,1,3,10);
INSERT INTO `Productos_Has_Colores` VALUES (61,1,4,10);
INSERT INTO `Productos_Has_Colores` VALUES (62,1,2,10);
INSERT INTO `Productos_Has_Colores` VALUES (62,1,3,10);
INSERT INTO `Productos_Has_Colores` VALUES (62,1,4,10);
INSERT INTO `Productos_Has_Colores` VALUES (63,1,2,12);
INSERT INTO `Productos_Has_Colores` VALUES (63,1,3,12);
INSERT INTO `Productos_Has_Colores` VALUES (63,1,4,12);
INSERT INTO `Productos_Has_Colores` VALUES (64,6,2,10);
INSERT INTO `Productos_Has_Colores` VALUES (64,6,3,10);
INSERT INTO `Productos_Has_Colores` VALUES (64,6,4,10);
INSERT INTO `Productos_Has_Colores` VALUES (65,6,2,10);
INSERT INTO `Productos_Has_Colores` VALUES (65,6,3,10);
INSERT INTO `Productos_Has_Colores` VALUES (65,6,4,10);
INSERT INTO `Productos_Has_Colores` VALUES (66,6,2,15);
INSERT INTO `Productos_Has_Colores` VALUES (66,6,3,15);
INSERT INTO `Productos_Has_Colores` VALUES (66,6,4,15);
INSERT INTO `Productos_Has_Colores` VALUES (67,1,2,15);
INSERT INTO `Productos_Has_Colores` VALUES (67,1,3,15);
INSERT INTO `Productos_Has_Colores` VALUES (67,1,4,15);
INSERT INTO `Productos_Has_Colores` VALUES (68,1,2,15);
INSERT INTO `Productos_Has_Colores` VALUES (68,1,3,15);
INSERT INTO `Productos_Has_Colores` VALUES (68,1,4,15);
INSERT INTO `Productos_Has_Colores` VALUES (69,1,2,15);
INSERT INTO `Productos_Has_Colores` VALUES (69,1,3,15);
INSERT INTO `Productos_Has_Colores` VALUES (69,1,4,15);
INSERT INTO `Productos_Has_Colores` VALUES (70,1,2,15);
INSERT INTO `Productos_Has_Colores` VALUES (70,1,3,15);
INSERT INTO `Productos_Has_Colores` VALUES (70,1,4,15);
INSERT INTO `Productos_Has_Colores` VALUES (71,1,2,15);
INSERT INTO `Productos_Has_Colores` VALUES (71,1,3,15);
INSERT INTO `Productos_Has_Colores` VALUES (71,1,4,15);
INSERT INTO `Productos_Has_Colores` VALUES (72,1,2,15);
INSERT INTO `Productos_Has_Colores` VALUES (72,1,3,15);
INSERT INTO `Productos_Has_Colores` VALUES (72,1,4,15);
INSERT INTO `Productos_Has_Colores` VALUES (73,1,2,10);
INSERT INTO `Productos_Has_Colores` VALUES (73,1,3,10);
INSERT INTO `Productos_Has_Colores` VALUES (73,1,4,10);
INSERT INTO `Productos_Has_Colores` VALUES (74,2,2,10);
INSERT INTO `Productos_Has_Colores` VALUES (74,2,3,10);
INSERT INTO `Productos_Has_Colores` VALUES (74,2,4,10);
INSERT INTO `Productos_Has_Colores` VALUES (75,4,2,6);
INSERT INTO `Productos_Has_Colores` VALUES (75,4,3,6);
INSERT INTO `Productos_Has_Colores` VALUES (75,4,4,6);
INSERT INTO `Productos_Has_Colores` VALUES (76,4,2,6);
INSERT INTO `Productos_Has_Colores` VALUES (76,4,3,6);
INSERT INTO `Productos_Has_Colores` VALUES (76,4,4,6);
INSERT INTO `Productos_Has_Colores` VALUES (77,4,2,6);
INSERT INTO `Productos_Has_Colores` VALUES (77,4,3,6);
INSERT INTO `Productos_Has_Colores` VALUES (77,4,4,6);
-- Variantes de esos 11 productos (color + talla M), igual que agregar_productos_con_imagen.sql
INSERT INTO `Productos_Has_Colores` VALUES (78,1,3,40);
INSERT INTO `Productos_Has_Colores` VALUES (79,1,3,40);
INSERT INTO `Productos_Has_Colores` VALUES (80,1,3,35);
INSERT INTO `Productos_Has_Colores` VALUES (81,1,3,30);
INSERT INTO `Productos_Has_Colores` VALUES (82,2,3,80);
INSERT INTO `Productos_Has_Colores` VALUES (83,2,3,80);
INSERT INTO `Productos_Has_Colores` VALUES (84,1,3,80);
INSERT INTO `Productos_Has_Colores` VALUES (85,1,3,70);
INSERT INTO `Productos_Has_Colores` VALUES (86,2,3,25);
INSERT INTO `Productos_Has_Colores` VALUES (87,2,3,45);
INSERT INTO `Productos_Has_Colores` VALUES (88,2,3,45);
INSERT INTO `Productos_Has_Colores` VALUES (89,1,2,15);
INSERT INTO `Productos_Has_Colores` VALUES (89,1,3,15);
INSERT INTO `Productos_Has_Colores` VALUES (89,1,4,15);
INSERT INTO `Productos_Has_Colores` VALUES (90,2,2,15);
INSERT INTO `Productos_Has_Colores` VALUES (90,2,3,15);
INSERT INTO `Productos_Has_Colores` VALUES (90,2,4,15);
INSERT INTO `Productos_Has_Colores` VALUES (91,8,2,10);
INSERT INTO `Productos_Has_Colores` VALUES (91,8,3,10);
INSERT INTO `Productos_Has_Colores` VALUES (91,8,4,10);
INSERT INTO `Productos_Has_Colores` VALUES (92,2,2,12);
INSERT INTO `Productos_Has_Colores` VALUES (92,2,3,12);
INSERT INTO `Productos_Has_Colores` VALUES (92,2,4,12);
INSERT INTO `Productos_Has_Colores` VALUES (93,1,2,12);
INSERT INTO `Productos_Has_Colores` VALUES (93,1,3,12);
INSERT INTO `Productos_Has_Colores` VALUES (93,1,4,12);
INSERT INTO `Productos_Has_Colores` VALUES (94,7,2,12);
INSERT INTO `Productos_Has_Colores` VALUES (94,7,3,12);
INSERT INTO `Productos_Has_Colores` VALUES (94,7,4,12);
INSERT INTO `Productos_Has_Colores` VALUES (95,1,2,10);
INSERT INTO `Productos_Has_Colores` VALUES (95,1,3,10);
INSERT INTO `Productos_Has_Colores` VALUES (95,1,4,10);
INSERT INTO `Productos_Has_Colores` VALUES (96,4,2,8);
INSERT INTO `Productos_Has_Colores` VALUES (96,4,3,8);
INSERT INTO `Productos_Has_Colores` VALUES (96,4,4,8);
INSERT INTO `Productos_Has_Colores` VALUES (97,6,2,8);
INSERT INTO `Productos_Has_Colores` VALUES (97,6,3,8);
INSERT INTO `Productos_Has_Colores` VALUES (97,6,4,8);
INSERT INTO `Productos_Has_Colores` VALUES (98,4,2,10);
INSERT INTO `Productos_Has_Colores` VALUES (98,4,3,10);
INSERT INTO `Productos_Has_Colores` VALUES (98,4,4,10);
INSERT INTO `Productos_Has_Colores` VALUES (99,4,2,10);
INSERT INTO `Productos_Has_Colores` VALUES (99,4,3,10);
INSERT INTO `Productos_Has_Colores` VALUES (99,4,4,10);
INSERT INTO `Productos_Has_Colores` VALUES (100,6,2,10);
INSERT INTO `Productos_Has_Colores` VALUES (100,6,3,10);
INSERT INTO `Productos_Has_Colores` VALUES (100,6,4,10);
INSERT INTO `Productos_Has_Colores` VALUES (101,1,2,10);
INSERT INTO `Productos_Has_Colores` VALUES (101,1,3,10);
INSERT INTO `Productos_Has_Colores` VALUES (101,1,4,10);
INSERT INTO `Productos_Has_Colores` VALUES (102,1,2,10);
INSERT INTO `Productos_Has_Colores` VALUES (102,1,3,10);
INSERT INTO `Productos_Has_Colores` VALUES (102,1,4,10);

SET FOREIGN_KEY_CHECKS = 1;

-- ===================== VERIFICACION =====================
-- Deberias ver: Categoria 2, SubCategoria 7, Producto 90, Colores 8, Talla 7,
-- Roles 2, Permisos 4, TipoDocumento 10, Configuracion_Sitio 1, Usuario 0.
SELECT 'Categoria' AS tabla, COUNT(*) AS filas FROM Categoria
UNION ALL SELECT 'SubCategoria', COUNT(*) FROM SubCategoria
UNION ALL SELECT 'Producto', COUNT(*) FROM Producto
UNION ALL SELECT 'Productos activos', COUNT(*) FROM Producto WHERE estado = 'Activo'
UNION ALL SELECT 'Productos_Has_Colores', COUNT(*) FROM Productos_Has_Colores
UNION ALL SELECT 'Colores', COUNT(*) FROM Colores
UNION ALL SELECT 'Talla', COUNT(*) FROM Talla
UNION ALL SELECT 'Unidad', COUNT(*) FROM Unidad
UNION ALL SELECT 'Roles', COUNT(*) FROM Roles
UNION ALL SELECT 'Permisos', COUNT(*) FROM Permisos
UNION ALL SELECT 'Roles_Has_Permisos', COUNT(*) FROM Roles_Has_Permisos
UNION ALL SELECT 'TipoDocumento', COUNT(*) FROM TipoDocumento
UNION ALL SELECT 'Configuracion_Sitio', COUNT(*) FROM Configuracion_Sitio
UNION ALL SELECT 'Usuario', COUNT(*) FROM Usuario;
