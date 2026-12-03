package com.soem.soem_actualizado.repository;

import com.soem.soem_actualizado.entity.Colores;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/** Acceso a la tabla Colores (antes: Controlador.ColoresDAO y parte de ProductosHasColoresDAO). */
@Repository
public interface ColoresRepository extends JpaRepository<Colores, Integer> {

    /** SELECT ... FROM Colores ORDER BY id_color */
    List<Colores> findAllByOrderByIdColorAsc();

    /** Misma consulta de ProductosHasColoresDAO.coloresDisponibles(idProducto). */
    @Query(value = "SELECT DISTINCT c.id_color, c.nombre_color, c.codigo_hexadecimal FROM Productos_Has_Colores v "
            + "JOIN Colores c ON c.id_color = v.Colores_id_color "
            + "WHERE v.Producto_id_producto = :idProducto AND v.cantidad_disponible > 0 ORDER BY c.id_color",
            nativeQuery = true)
    List<Colores> coloresDisponibles(@Param("idProducto") int idProducto);
}
