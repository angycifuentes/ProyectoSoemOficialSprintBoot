package com.soem.soem_actualizado.repository;

import com.soem.soem_actualizado.entity.ConfiguracionSitio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/** Acceso a la tabla Configuracion_Sitio (antes: Controlador.ConfiguracionDAO). */
@Repository
public interface ConfiguracionSitioRepository extends JpaRepository<ConfiguracionSitio, Integer> {

    /** Mismo UPDATE de ConfiguracionDAO.actualizar(...): ... WHERE id_config = 1 */
    @Modifying
    @Transactional
    @Query("UPDATE ConfiguracionSitio c SET c.nombreTienda = :nombreTienda, c.logoUrl = :logoUrl, "
            + "c.faviconUrl = :faviconUrl, c.colorPrimario = :colorPrimario, c.colorSecundario = :colorSecundario, "
            + "c.colorAcento = :colorAcento, c.contactoWhatsapp = :contactoWhatsapp, c.contactoEmail = :contactoEmail, "
            + "c.descripcionTienda = :descripcionTienda WHERE c.idConfig = 1")
    int actualizar(@Param("nombreTienda") String nombreTienda,
                   @Param("logoUrl") String logoUrl,
                   @Param("faviconUrl") String faviconUrl,
                   @Param("colorPrimario") String colorPrimario,
                   @Param("colorSecundario") String colorSecundario,
                   @Param("colorAcento") String colorAcento,
                   @Param("contactoWhatsapp") String contactoWhatsapp,
                   @Param("contactoEmail") String contactoEmail,
                   @Param("descripcionTienda") String descripcionTienda);
}
