package com.soem.soem_actualizado.repository;

import com.soem.soem_actualizado.entity.Talla;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/** Acceso a la tabla Talla (antes: Controlador.TallaDAO y parte de ProductosHasColoresDAO). */
@Repository
public interface TallaRepository extends JpaRepository<Talla, Integer> {

    /** SELECT ... FROM Talla ORDER BY id_talla */
    List<Talla> findAllByOrderByIdTallaAsc();

    /** Misma consulta de ProductosHasColoresDAO.tallasDisponibles(idProducto). */
    @Query(value = "SELECT DISTINCT t.id_talla, t.nombre_talla FROM Productos_Has_Colores v "
            + "JOIN Talla t ON t.id_talla = v.Talla_id_talla "
            + "WHERE v.Producto_id_producto = :idProducto AND v.cantidad_disponible > 0 ORDER BY t.id_talla",
            nativeQuery = true)
    List<Talla> tallasDisponibles(@Param("idProducto") int idProducto);
}
