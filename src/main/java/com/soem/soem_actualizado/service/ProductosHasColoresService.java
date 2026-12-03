package com.soem.soem_actualizado.service;

import com.soem.soem_actualizado.entity.Colores;
import com.soem.soem_actualizado.entity.ProductosHasColores;
import com.soem.soem_actualizado.entity.Talla;
import com.soem.soem_actualizado.repository.ColoresRepository;
import com.soem.soem_actualizado.repository.ProductosHasColoresRepository;
import com.soem.soem_actualizado.repository.TallaRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionException;

/** Variantes producto-color-talla. Reemplaza a Controlador.ProductosHasColoresDAO. */
@Service
public class ProductosHasColoresService {

    private final ProductosHasColoresRepository variantesRepository;
    private final TallaRepository tallaRepository;
    private final ColoresRepository coloresRepository;

    public ProductosHasColoresService(ProductosHasColoresRepository variantesRepository,
                                      TallaRepository tallaRepository,
                                      ColoresRepository coloresRepository) {
        this.variantesRepository = variantesRepository;
        this.tallaRepository = tallaRepository;
        this.coloresRepository = coloresRepository;
    }

    /** Inserta la variante o, si ya existe (mismo producto+color+talla), actualiza su cantidad. */
    public boolean guardarVariante(ProductosHasColores v) {
        try {
            return variantesRepository.guardarVariante(v.getProductoIdProducto(), v.getColoresIdColor(),
                    v.getTallaIdTalla(), v.getCantidadDisponible()) > 0;
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al guardar variante producto-color-talla: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarVariante(int idProducto, int idColor, int idTalla) {
        try {
            return variantesRepository.eliminarVariante(idProducto, idColor, idTalla) > 0;
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al eliminar variante producto-color-talla: " + e.getMessage());
            return false;
        }
    }

    public List<ProductosHasColores> listarPorProducto(int idProducto) {
        try {
            return variantesRepository.findByProductoIdProductoOrderByColoresIdColorAscTallaIdTallaAsc(idProducto);
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al listar variantes del producto: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /** Tallas con stock configurado para este producto, para mostrar solo las suyas en la ficha. */
    public List<Talla> tallasDisponibles(int idProducto) {
        try {
            return tallaRepository.tallasDisponibles(idProducto);
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al listar tallas disponibles del producto: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /** Colores con stock configurado para este producto, para mostrar solo los suyos en la ficha. */
    public List<Colores> coloresDisponibles(int idProducto) {
        try {
            return coloresRepository.coloresDisponibles(idProducto);
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al listar colores disponibles del producto: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
