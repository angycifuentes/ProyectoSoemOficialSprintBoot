package com.soem.soem_actualizado.repository;

import com.soem.soem_actualizado.entity.Producto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/** Acceso a la tabla Producto (antes: las consultas SQL de Controlador.ProductoDAO). */
@Repository
public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    /** SELECT ... FROM Producto WHERE Categoria_id_categoria = ? */
    List<Producto> findByCategoriaIdCategoria(int categoriaIdCategoria);

    /** SELECT ... FROM Producto WHERE estado = ? */
    List<Producto> findByEstado(String estado);

    /**
     * Misma consulta de TiendaDAO.deseos(usuarioId): los productos guardados en la
     * lista de deseos del usuario, del mas reciente al mas antiguo.
     */
    @Query(value = "SELECT p.* FROM Lista_Deseos d JOIN Producto p ON p.id_producto = d.Producto_id_producto "
            + "WHERE d.Usuario_id_usuario = :usuarioId ORDER BY d.fecha_agregado DESC",
            nativeQuery = true)
    List<Producto> productosEnDeseos(@Param("usuarioId") int usuarioId);
}
