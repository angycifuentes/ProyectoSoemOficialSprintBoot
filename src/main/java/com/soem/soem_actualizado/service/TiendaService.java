package com.soem.soem_actualizado.service;

import com.soem.soem_actualizado.entity.Producto;
import com.soem.soem_actualizado.entity.Usuario;
import com.soem.soem_actualizado.repository.ListaDeseosRepository;
import com.soem.soem_actualizado.repository.ProductoRepository;
import com.soem.soem_actualizado.repository.UsuarioRepository;
import java.util.ArrayList;
import java.util.List;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionException;

/** Lista de deseos y perfil del cliente. Reemplaza a Controlador.TiendaDAO. */
@Service
public class TiendaService {

    private final ListaDeseosRepository listaDeseosRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public TiendaService(ListaDeseosRepository listaDeseosRepository,
                         ProductoRepository productoRepository,
                         UsuarioRepository usuarioRepository) {
        this.listaDeseosRepository = listaDeseosRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public int contarDeseos(int usuarioId) {
        try {
            return (int) listaDeseosRepository.countByUsuarioIdUsuario(usuarioId);
        } catch (DataAccessException | TransactionException ex) {
            return 0;
        }
    }

    public boolean enDeseos(int usuarioId, int productoId) {
        try {
            return listaDeseosRepository.existsByUsuarioIdUsuarioAndProductoIdProducto(usuarioId, productoId);
        } catch (DataAccessException | TransactionException ex) {
            return false;
        }
    }

    public boolean agregarDeseo(int usuarioId, int productoId) {
        try {
            listaDeseosRepository.agregar(usuarioId, productoId);
            return true;
        } catch (DataAccessException | TransactionException ex) {
            return false;
        }
    }

    public boolean eliminarDeseo(int usuarioId, int productoId) {
        try {
            return listaDeseosRepository.eliminar(usuarioId, productoId) > 0;
        } catch (DataAccessException | TransactionException ex) {
            return false;
        }
    }

    /** Productos de la lista de deseos (precio tal cual esta guardado, igual que TiendaDAO.deseos). */
    public List<Producto> deseos(int usuarioId) {
        try {
            return productoRepository.productosEnDeseos(usuarioId);
        } catch (DataAccessException | TransactionException ex) {
            return new ArrayList<>();
        }
    }

    /** Datos del perfil (antes devolvia un Map con las columnas; ahora el Usuario completo). */
    public Usuario perfil(int usuarioId) {
        try {
            return usuarioRepository.findById(usuarioId).orElse(null);
        } catch (DataAccessException | TransactionException ex) {
            return null;
        }
    }

    public boolean actualizarPerfil(int id, String nombre, String apellido, String telefono, String direccion) {
        try {
            return usuarioRepository.actualizarPerfil(id, nombre, apellido, telefono, direccion) > 0;
        } catch (DataAccessException | TransactionException ex) {
            return false;
        }
    }
}
