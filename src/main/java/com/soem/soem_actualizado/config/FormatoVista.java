package com.soem.soem_actualizado.config;

import com.soem.soem_actualizado.entity.Producto;
import java.sql.Timestamp;
import java.text.NumberFormat;
import java.util.Locale;
import org.springframework.stereotype.Component;

/**
 * Pequeños calculos que las paginas JSP hacian con codigo Java (<% ... %>).
 * En Thymeleaf se llaman asi:  th:text="${@formato.cop(producto.precioProducto)}"
 * (la @ significa "el bean de Spring llamado formato").
 *
 * Las formulas son EXACTAMENTE las mismas de los JSP para que los numeros salgan iguales.
 */
@Component("formato")
public class FormatoVista {

    public FormatoVista() {
    }

    /** Pesos colombianos: NumberFormat.getCurrencyInstance(new Locale("es","CO")), igual que en los JSP. */
    public String cop(Number valor) {
        NumberFormat cop = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));
        return cop.format(valor);
    }

    /** Precio a mostrar: el de oferta si hay, si no el normal. */
    public double precio(Producto p) {
        return p.getPrecioOferta() != null ? p.getPrecioOferta() : p.getPrecioProducto();
    }

    /** Porcentaje de descuento: (int)((precio - oferta) * 100 / precio), 0 si no hay oferta. */
    public int descuento(Producto p) {
        return p.getPrecioOferta() == null ? 0
                : (int) ((p.getPrecioProducto() - p.getPrecioOferta()) * 100 / p.getPrecioProducto());
    }

    /** Ruta de una imagen: si empieza por http se usa tal cual; si no, "/" + ruta (igual que ctx + "/" + imagen). */
    public String urlImagen(String valor) {
        if (valor != null && valor.startsWith("http")) {
            return valor;
        }
        return "/" + valor;
    }

    /** Igual que urlImagenCategoria(...) de home.jsp: si la categoria no tiene imagen, se usa la de respaldo. */
    public String urlImagenCategoria(String valor, String respaldo) {
        if (valor == null) return respaldo;
        return valor.startsWith("http") ? valor : "/" + valor;
    }

    /** Precio sin decimales para los campos de texto del formulario de admin: (long) precio. */
    public long entero(float valor) {
        return (long) valor;
    }

    /** Precio de oferta sin decimales: precioOferta.longValue(). */
    public long enteroOferta(Double valor) {
        return valor.longValue();
    }

    /**
     * Valor para los campos type="datetime-local" del formulario de productos:
     * fecha.toLocalDateTime().toString(), igual que en admin_productos.jsp (ej: 2026-11-29T14:43).
     */
    public String fechaHoraFormulario(Timestamp fecha) {
        return fecha.toLocalDateTime().toString();
    }

    /** "Ahorras ...": precio normal menos el precio que se cobra (ficha de producto). */
    public double ahorro(Producto p) {
        return p.getPrecioProducto() - precio(p);
    }
}
