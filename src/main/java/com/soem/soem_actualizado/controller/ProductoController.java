package com.soem.soem_actualizado.controller;

import com.soem.soem_actualizado.entity.Producto;
import com.soem.soem_actualizado.service.ConfiguracionService;
import com.soem.soem_actualizado.service.ProductoService;
import com.soem.soem_actualizado.service.ProductosHasColoresService;
import com.soem.soem_actualizado.service.TiendaService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Ficha de un producto. Reemplaza a Servlets.ProductoServlet (@WebServlet("/producto")). */
@Controller
public class ProductoController {

    private final ProductoService productoService;
    private final ProductosHasColoresService variantesService;
    private final TiendaService tiendaService;
    private final ConfiguracionService configuracionService;

    public ProductoController(ProductoService productoService,
                              ProductosHasColoresService variantesService,
                              TiendaService tiendaService,
                              ConfiguracionService configuracionService) {
        this.productoService = productoService;
        this.variantesService = variantesService;
        this.tiendaService = tiendaService;
        this.configuracionService = configuracionService;
    }

    @GetMapping("/producto")
    public String producto(@RequestParam(value = "id", required = false) String idProductoStr,
                           HttpServletRequest request, Model model) {

        if (idProductoStr == null || idProductoStr.isEmpty()) {
            return "redirect:/home";
        }

        try {
            int idProducto = Integer.parseInt(idProductoStr);
            Producto producto = productoService.consultarProducto(idProducto);

            if (producto != null) {
                model.addAttribute("producto", producto);
                model.addAttribute("tallasProducto", variantesService.tallasDisponibles(idProducto));
                model.addAttribute("coloresProducto", variantesService.coloresDisponibles(idProducto));
                Integer usuarioId = (Integer) request.getSession().getAttribute("usuarioId");
                if (usuarioId != null) {
                    model.addAttribute("enFavoritos", tiendaService.enDeseos(usuarioId, idProducto));
                }

                // Calcular descuento si existe
                if (producto.getPrecioOferta() != null && producto.getPrecioOferta() > 0) {
                    double descuento = ((producto.getPrecioProducto() - producto.getPrecioOferta()) / producto.getPrecioProducto()) * 100;
                    double ahorrosPesos = producto.getPrecioProducto() - producto.getPrecioOferta();
                    model.addAttribute("descuento", (int) descuento);
                    model.addAttribute("ahorros", ahorrosPesos);
                }

                // Numero de WhatsApp para el boton "Comprar por WhatsApp" (antes se calculaba en producto.jsp)
                String numeroWhatsapp = configuracionService.obtener().getContactoWhatsapp().replaceAll("\\D", "");
                if (!numeroWhatsapp.startsWith("57")) numeroWhatsapp = "57" + numeroWhatsapp;
                model.addAttribute("numeroWhatsapp", numeroWhatsapp);

                return "producto";
            } else {
                return "redirect:/home";
            }
        } catch (NumberFormatException e) {
            return "redirect:/home";
        }
    }
}
