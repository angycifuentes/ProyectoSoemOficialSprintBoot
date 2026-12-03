package com.soem.soem_actualizado.repository;

import com.soem.soem_actualizado.entity.ProductosHasColores;
import com.soem.soem_actualizado.entity.ProductosHasColoresId;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/** Acceso a la tabla Productos_Has_Colores (antes: Controlador.ProductosHasColoresDAO). */
@Repository
public interface ProductosHasColoresRepository extends JpaRepository<ProductosHasColores, ProductosHasColoresId> {

    /** Mismo SQL de ProductosHasColoresDAO.guardarVariante(...): inserta o, si ya existe, actualiza la cantidad. */
    @Modifying
    @Transactional
    @Query(value = "INSERT INTO Productos_Has_Colores (Producto_id_producto, Colores_id_color, Talla_id_talla, cantidad_disponible) "
            + "VALUES (:productoId, :colorId, :tallaId, :cantidad) "
            + "ON DUPLICATE KEY UPDATE cantidad_disponible = VALUES(cantidad_disponible)",
            nativeQuery = true)
    int guardarVariante(@Param("productoId") int productoId, @Param("colorId") int colorId,
                        @Param("tallaId") int tallaId, @Param("cantidad") int cantidad);

    /** DELETE FROM Productos_Has_Colores WHERE Producto_id_producto = ? AND Colores_id_color = ? AND Talla_id_talla = ? */
    @Modifying
    @Transactional
    @Query("DELETE FROM ProductosHasColores v WHERE v.productoIdProducto = :productoId "
            + "AND v.coloresIdColor = :colorId AND v.tallaIdTalla = :tallaId")
    int eliminarVariante(@Param("productoId") int productoId, @Param("colorId") int colorId, @Param("tallaId") int tallaId);

    /** SELECT ... WHERE Producto_id_producto = ? ORDER BY Colores_id_color, Talla_id_talla */
    List<ProductosHasColores> findByProductoIdProductoOrderByColoresIdColorAscTallaIdTallaAsc(int productoIdProducto);
}
