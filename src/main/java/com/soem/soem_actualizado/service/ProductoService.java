package com.soem.soem_actualizado.service;

import com.soem.soem_actualizado.entity.Producto;
import com.soem.soem_actualizado.repository.ProductoRepository;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionException;

/**
 * Logica de productos. Reemplaza a Controlador.ProductoDAO (mismos metodos, misma logica).
 *
 * INYECCION POR CONSTRUCTOR: Spring crea el ProductoRepository y nos lo entrega
 * en el constructor. Es lo mismo que el proyecto guia hace con @Autowired sobre
 * el atributo, pero mas claro: se ve exactamente que necesita la clase para funcionar.
 */
@Service
public class ProductoService {

    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    /* ===================== INSERTAR PRODUCTO ===================== */
    public boolean insertarProducto(Producto miProducto) {
        try {
            if (miProducto.getEstado() == null) {
                miProducto.setEstado("Activo");
            }
            miProducto.setIdProducto(null);
            productoRepository.save(miProducto);
            return true;
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al insertar producto: " + e.getMessage());
            return false;
        }
    }

    /* ===================== CONSULTAR PRODUCTO ===================== */
    public Producto consultarProducto(int idProducto) {
        return consultarProducto(idProducto, true);
    }

    /**
     * Igual que consultarProducto(id), pero sin anular precio_oferta cuando
     * la oferta esta fuera de su ventana de vigencia. La usa el formulario
     * de edicion del admin (AdminProductoController), que necesita ver y
     * conservar el valor guardado aunque la oferta todavia no empiece o ya
     * haya terminado.
     */
    public Producto consultarProductoCrudo(int idProducto) {
        return consultarProducto(idProducto, false);
    }

    private Producto consultarProducto(int idProducto, boolean aplicarVigencia) {
        try {
            Optional<Producto> encontrado = productoRepository.findById(idProducto);
            if (encontrado.isEmpty()) {
                return null;
            }
            return aplicarVigencia(encontrado.get(), aplicarVigencia);
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al consultar producto: " + e.getMessage());
            return null;
        }
    }

    /* ===================== ACTUALIZAR PRODUCTO ===================== */
    public boolean actualizarProducto(Producto miProducto) {
        try {
            if (miProducto.getIdProducto() == null || !productoRepository.existsById(miProducto.getIdProducto())) {
                return false;
            }
            productoRepository.save(miProducto);
            return true;
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al actualizar producto: " + e.getMessage());
            return false;
        }
    }

    /* ===================== MODIFICAR PRODUCTO ===================== */
    public boolean modificarProducto(Producto miProducto) {
        return actualizarProducto(miProducto);
    }

    /* ===================== ELIMINAR PRODUCTO ===================== */
    public boolean eliminarProducto(int idProducto) {
        try {
            if (!productoRepository.existsById(idProducto)) {
                return false;
            }
            productoRepository.deleteById(idProducto);
            return true;
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al eliminar producto: " + e.getMessage()
                    + "\nNota: Si el producto tiene relaciones (Detalle_Factura, Carrito, Colores) primero debes eliminarlas.");
            return false;
        }
    }

    /* ===================== LISTAR TODOS LOS PRODUCTOS ===================== */
    public List<Producto> listarProductos() {
        try {
            return aplicarVigencia(productoRepository.findAll());
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al listar productos: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /* ===================== LISTAR PRODUCTOS POR CATEGORIA ===================== */
    public List<Producto> consultarProductosPorCategoria(int idCategoria) {
        try {
            return aplicarVigencia(productoRepository.findByCategoriaIdCategoria(idCategoria));
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al consultar productos por categoria: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /* ===================== LISTAR PRODUCTOS POR ESTADO ===================== */
    public List<Producto> listarProductosPorEstado(String estado) {
        try {
            return aplicarVigencia(productoRepository.findByEstado(estado));
        } catch (DataAccessException | TransactionException e) {
            System.out.println("Error al listar productos por estado: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /* ===================== HELPER: VIGENCIA DE LA OFERTA ===================== */
    /** Equivale al mapearProducto(rs) del DAO: aplica la vigencia de la oferta a cada producto. */
    private List<Producto> aplicarVigencia(List<Producto> productos) {
        List<Producto> lista = new ArrayList<>();
        for (Producto p : productos) {
            lista.add(aplicarVigencia(p, true));
        }
        return lista;
    }

    /**
     * Si la oferta no esta vigente se muestra como si no existiera (precio_oferta = null),
     * igual que en ProductoDAO.mapearProducto(rs, aplicarVigencia).
     * Esto NO cambia la base de datos: el objeto ya esta "desconectado" de JPA
     * (spring.jpa.open-in-view=false), solo cambia lo que se muestra.
     */
    private Producto aplicarVigencia(Producto miProducto, boolean aplicarVigencia) {
        if (aplicarVigencia && miProducto.getPrecioOferta() != null
                && !ofertaVigente(miProducto.getFechaInicioOferta(), miProducto.getFechaFinOferta())) {
            miProducto.setPrecioOferta(null);
        }
        return miProducto;
    }

    /**
     * Una oferta sin fechas es siempre vigente; con fechas, solo lo es dentro
     * de la ventana [inicio, fin].
     */
    public static boolean ofertaVigente(Timestamp inicio, Timestamp fin) {
        long ahora = System.currentTimeMillis();
        if (inicio != null && ahora < inicio.getTime()) return false;
        if (fin != null && ahora > fin.getTime()) return false;
        return true;
    }
}
