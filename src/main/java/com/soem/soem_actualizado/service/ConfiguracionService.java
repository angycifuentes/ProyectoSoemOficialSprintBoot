package com.soem.soem_actualizado.service;

import com.soem.soem_actualizado.entity.ConfiguracionSitio;
import com.soem.soem_actualizado.repository.ConfiguracionSitioRepository;
import java.util.Optional;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionException;

/** Identidad de la tienda (nombre, colores, WhatsApp...). Reemplaza a Controlador.ConfiguracionDAO. */
@Service
public class ConfiguracionService {

    private final ConfiguracionSitioRepository configuracionSitioRepository;

    public ConfiguracionService(ConfiguracionSitioRepository configuracionSitioRepository) {
        this.configuracionSitioRepository = configuracionSitioRepository;
    }

    /** Lee la fila id_config = 1. Si no existe (o falla la base), devuelve los valores predeterminados. */
    public ConfiguracionSitio obtener() {
        ConfiguracionSitio c = valoresPredeterminados();
        try {
            Optional<ConfiguracionSitio> fila = configuracionSitioRepository.findById(1);
            if (fila.isPresent()) {
                ConfiguracionSitio bd = fila.get();
                c.setNombreTienda(bd.getNombreTienda());
                c.setLogoUrl(bd.getLogoUrl());
                c.setFaviconUrl(bd.getFaviconUrl());
                c.setColorPrimario(bd.getColorPrimario());
                c.setColorSecundario(bd.getColorSecundario());
                c.setColorAcento(bd.getColorAcento());
                c.setContactoWhatsapp(bd.getContactoWhatsapp());
                c.setContactoEmail(bd.getContactoEmail());
                c.setDescripcionTienda(bd.getDescripcionTienda());
            }
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al obtener configuración del sitio: " + e.getMessage());
        }
        return c;
    }

    public boolean actualizar(ConfiguracionSitio c) {
        try {
            return configuracionSitioRepository.actualizar(c.getNombreTienda(), c.getLogoUrl(), c.getFaviconUrl(),
                    c.getColorPrimario(), c.getColorSecundario(), c.getColorAcento(), c.getContactoWhatsapp(),
                    c.getContactoEmail(), c.getDescripcionTienda()) > 0;
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al actualizar configuración del sitio: " + e.getMessage());
            return false;
        }
    }

    private ConfiguracionSitio valoresPredeterminados() {
        ConfiguracionSitio c = new ConfiguracionSitio();
        c.setIdConfig(1);
        c.setNombreTienda("SOEM Oficial");
        c.setColorPrimario("#000000");
        c.setColorSecundario("#FFFFFF");
        c.setColorAcento("#C9A24D");
        c.setContactoWhatsapp("3150846031");
        return c;
    }
}
