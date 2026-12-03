package com.soem.soem_actualizado.repository;

import com.soem.soem_actualizado.entity.ListaDeseos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/** Acceso a la tabla Lista_Deseos (antes: parte de Controlador.TiendaDAO). */
@Repository
public interface ListaDeseosRepository extends JpaRepository<ListaDeseos, Integer> {

    /** SELECT COUNT(*) FROM Lista_Deseos WHERE Usuario_id_usuario = ? */
    long countByUsuarioIdUsuario(Integer usuarioIdUsuario);

    /** SELECT 1 FROM Lista_Deseos WHERE Usuario_id_usuario = ? AND Producto_id_producto = ? */
    boolean existsByUsuarioIdUsuarioAndProductoIdProducto(Integer usuarioIdUsuario, Integer productoIdProducto);

    /** Mismo INSERT IGNORE de TiendaDAO.agregarDeseo(...) (si ya estaba, no hace nada). */
    @Modifying
    @Transactional
    @Query(value = "INSERT IGNORE INTO Lista_Deseos (Usuario_id_usuario, Producto_id_producto) VALUES (:usuarioId, :productoId)",
            nativeQuery = true)
    int agregar(@Param("usuarioId") int usuarioId, @Param("productoId") int productoId);

    /** DELETE FROM Lista_Deseos WHERE Usuario_id_usuario = ? AND Producto_id_producto = ? */
    @Modifying
    @Transactional
    @Query("DELETE FROM ListaDeseos d WHERE d.usuarioIdUsuario = :usuarioId AND d.productoIdProducto = :productoId")
    int eliminar(@Param("usuarioId") Integer usuarioId, @Param("productoId") Integer productoId);
}
