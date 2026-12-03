-- =====================================================================
-- SOEM Oficial - ACTUALIZAR una base soem_oficial que YA EXISTE para que
-- todos los productos visibles en la tienda tengan foto.
-- NO borra usuarios ni otros datos. Se puede ejecutar varias veces.
--   1) Agrega los 11 productos con foto que faltaban (tu script
--      agregar_productos_con_imagen.sql, copiado tal cual abajo).
--   2) Deja Inactivo el producto de prueba 'camisa' (#143), que no tiene foto.
-- Ejecutalo en tu conexion de MySQL de XAMPP localhost:3306.
-- =====================================================================
-- Agrega a una base soem_oficial YA EXISTENTE los productos que tienen foto
-- incluida en el proyecto (web/assets/productos).
-- No borra ni modifica nada; se puede ejecutar varias veces sin duplicar.
USE soem_oficial;

-- Subcategoria "Busos" para Hombres (si no existe)
INSERT INTO SubCategoria (nombre_subcategoria, Categoria_id_categoria)
SELECT 'Busos', c.id_categoria FROM Categoria c
WHERE c.nombre_categoria = 'Hombres'
  AND NOT EXISTS (SELECT 1 FROM SubCategoria s WHERE s.nombre_subcategoria = 'Busos' AND s.Categoria_id_categoria = c.id_categoria);

DROP TEMPORARY TABLE IF EXISTS tmp_nuevos;
CREATE TEMPORARY TABLE tmp_nuevos (
    nombre VARCHAR(255), descripcion TEXT, precio DECIMAL(12,2), oferta DECIMAL(12,2),
    stock INT, imagen VARCHAR(500), subcategoria VARCHAR(100), color VARCHAR(50)
);
INSERT INTO tmp_nuevos VALUES
('Jean negro Ángel','Jean negro de corte recto con estampado de ángel.',129999,109999,40,'assets/productos/jean-negro-angel.png','Pantalones','Negro'),
('Jean negro Dragón','Jean negro con gráfico de dragón.',129999,NULL,40,'assets/productos/jean-negro-dragon.png','Pantalones','Negro'),
('Jean negro y rojo','Jean negro con detalles en rojo.',134999,NULL,35,'assets/productos/jean-negro-rojo.png','Pantalones','Negro'),
('Jean gris Araña','Jean gris con estampado de araña.',124999,99999,30,'assets/productos/jean-gris-arana.png','Pantalones','Negro'),
('Camiseta blanca gráfica','Camiseta blanca de algodón con gráfico frontal.',59999,NULL,80,'assets/productos/camiseta-blanca-grafica.png','Camisas','Blanco'),
('Camiseta blanca tribal','Camiseta blanca con estampado tribal.',59999,49999,80,'assets/productos/camiseta-blanca-tribal.png','Camisas','Blanco'),
('Camiseta negra gráfica','Camiseta negra de algodón con gráfico frontal.',59999,NULL,80,'assets/productos/camiseta-negra-grafica.png','Camisas','Negro'),
('Camiseta negra print','Camiseta negra con print de alto contraste.',64999,NULL,70,'assets/productos/camiseta-negra-print.png','Camisas','Negro'),
('Chaqueta blanca track','Chaqueta deportiva blanca tipo track.',149999,129999,25,'assets/productos/chaqueta-blanca-track.png','Chaquetas','Blanco'),
('Buso blanco tribal','Buso blanco con capota y estampado tribal.',109999,NULL,45,'assets/productos/buso-blanco-tribal.png','Busos','Blanco'),
('Buso gris anime','Buso gris con capota y gráfico anime.',109999,89999,45,'assets/productos/buso-gris-anime.png','Busos','Blanco');

-- Productos (todos en Hombres), solo si esa imagen no esta ya usada
INSERT INTO Producto (nombre_producto, descripcion, precio_producto, precio_oferta, cantidad_stock, imagen_principal, Categoria_id_categoria, SubCategoria_id_subcategoria)
SELECT t.nombre, t.descripcion, t.precio, t.oferta, t.stock, t.imagen, c.id_categoria, s.id_subcategoria
FROM tmp_nuevos t
JOIN Categoria c ON c.nombre_categoria = 'Hombres'
JOIN SubCategoria s ON s.nombre_subcategoria = t.subcategoria AND s.Categoria_id_categoria = c.id_categoria
WHERE NOT EXISTS (SELECT 1 FROM Producto p WHERE p.imagen_principal = t.imagen);

-- Variante (color + talla M) con el stock del producto
INSERT INTO Productos_Has_Colores (Producto_id_producto, Colores_id_color, Talla_id_talla, cantidad_disponible)
SELECT p.id_producto, co.id_color, ta.id_talla, t.stock
FROM tmp_nuevos t
JOIN Producto p ON p.imagen_principal = t.imagen
JOIN Colores co ON co.nombre_color = t.color
JOIN Talla ta ON ta.nombre_talla = 'M'
WHERE NOT EXISTS (SELECT 1 FROM Productos_Has_Colores v WHERE v.Producto_id_producto = p.id_producto);

DROP TEMPORARY TABLE tmp_nuevos;

-- Producto de prueba sin foto: fuera de la tienda (sigue visible en el admin)
UPDATE Producto SET estado = 'Inactivo' WHERE id_producto = 143 AND imagen_principal IS NULL;
