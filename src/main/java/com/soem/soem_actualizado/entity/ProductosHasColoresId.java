package com.soem.soem_actualizado.entity;

import java.io.Serializable;
import java.util.Objects;

/**
 * Llave primaria compuesta de la tabla Productos_Has_Colores.
 * La tabla no tiene un solo id: su PRIMARY KEY es (Producto_id_producto, Colores_id_color, Talla_id_talla).
 * JPA exige una clase aparte (con equals y hashCode) para representar esa llave.
 */
public class ProductosHasColoresId implements Serializable {

    private static final long serialVersionUID = 1L;

    private int productoIdProducto;
    private int coloresIdColor;
    private int tallaIdTalla;

    public ProductosHasColoresId() {
    }

    public ProductosHasColoresId(int productoIdProducto, int coloresIdColor, int tallaIdTalla) {
        this.productoIdProducto = productoIdProducto;
        this.coloresIdColor = coloresIdColor;
        this.tallaIdTalla = tallaIdTalla;
    }

    public int getProductoIdProducto() {
        return productoIdProducto;
    }

    public void setProductoIdProducto(int productoIdProducto) {
        this.productoIdProducto = productoIdProducto;
    }

    public int getColoresIdColor() {
        return coloresIdColor;
    }

    public void setColoresIdColor(int coloresIdColor) {
        this.coloresIdColor = coloresIdColor;
    }

    public int getTallaIdTalla() {
        return tallaIdTalla;
    }

    public void setTallaIdTalla(int tallaIdTalla) {
        this.tallaIdTalla = tallaIdTalla;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProductosHasColoresId)) return false;
        ProductosHasColoresId otro = (ProductosHasColoresId) o;
        return productoIdProducto == otro.productoIdProducto && coloresIdColor == otro.coloresIdColor && tallaIdTalla == otro.tallaIdTalla;
    }

    @Override
    public int hashCode() {
        return Objects.hash(productoIdProducto, coloresIdColor, tallaIdTalla);
    }
}
