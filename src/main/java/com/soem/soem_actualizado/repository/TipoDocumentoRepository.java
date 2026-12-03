package com.soem.soem_actualizado.repository;

import com.soem.soem_actualizado.entity.TipoDocumento;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/** Acceso a la tabla TipoDocumento (antes: Controlador.TipoDocumentoDAO). */
@Repository
public interface TipoDocumentoRepository extends JpaRepository<TipoDocumento, Integer> {

    /** SELECT idTipoDocumento, nombre_tipo FROM TipoDocumento ORDER BY idTipoDocumento */
    List<TipoDocumento> findAllByOrderByIdTipoDocumentoAsc();
}
