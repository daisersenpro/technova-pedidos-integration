package cl.duoc.isi.abu.translator;

import cl.duoc.isi.abu.modelo.*;
import cl.duoc.isi.abu.pipeline.Mensaje;
import cl.duoc.isi.abu.pipeline.Procesador;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Message Translator - Transforma JSON de Marketplace a formato canónico
 * 
 * Entrada: JSON de Marketplace (enriquecido con costoEnvio)
 * Salida: JSON Canónico
 */
public class MarketplaceTranslator implements Procesador {
    private static final Gson gson = new Gson();
    private static final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @Override
    public Mensaje procesar(Mensaje mensaje) throws Exception {
        System.out.println("  [MarketplaceTranslator] Transformando JSON Marketplace → JSON Canónico");
        
        // 1. Parsear JSON de entrada
        JsonObject jsonMarketplace = gson.fromJson(mensaje.getContenido(), JsonObject.class);
        
        // 2. Crear modelo canónico
        PedidoCanonico pedido = new PedidoCanonico();
        
        // 2.1 Metadatos
        Metadatos metadatos = new Metadatos();
        metadatos.setPedidoId(jsonMarketplace.get("id").getAsString());
        metadatos.setOrigen("marketplace");
        metadatos.setEstado("pendiente");
        
        String fechaStr = jsonMarketplace.get("fecha").getAsString();
        metadatos.setFechaPedido(LocalDateTime.parse(fechaStr, formatter));
        pedido.setMetadatos(metadatos);
        
        // 2.2 Cliente
        JsonObject clienteJson = jsonMarketplace.getAsJsonObject("cliente");
        Cliente cliente = new Cliente();
        cliente.setNombre(clienteJson.get("nombre").getAsString());
        cliente.setApellido(clienteJson.get("apellido").getAsString());
        cliente.setTipoIdentificacion("RUT");
        cliente.setIdentificacion(clienteJson.get("rut").getAsString());
        pedido.setCliente(cliente);
        
        // 2.3 Dirección
        JsonObject direccionJson = jsonMarketplace.getAsJsonObject("direccion");
        Direccion direccion = new Direccion();
        direccion.setCalle(direccionJson.get("calle").getAsString());
        direccion.setNumero(direccionJson.get("numero").getAsString());
        direccion.setComuna(direccionJson.get("comuna").getAsString());
        direccion.setCiudad(direccionJson.get("ciudad").getAsString());
        direccion.setPais("Chile");
        pedido.setDireccion(direccion);
        
        // 2.4 Contacto (no viene en Marketplace, usar valores por defecto)
        Contacto contacto = new Contacto();
        contacto.setEmail("");
        contacto.setTelefono("");
        pedido.setContacto(contacto);
        
        // 2.5 Productos
        JsonArray itemsJson = jsonMarketplace.getAsJsonArray("items");
        Producto[] productos = new Producto[itemsJson.size()];
        
        for (int i = 0; i < itemsJson.size(); i++) {
            JsonObject itemJson = itemsJson.get(i).getAsJsonObject();
            Producto producto = new Producto();
            producto.setNombre(itemJson.get("nombre").getAsString());
            producto.setCantidad(itemJson.get("cantidad").getAsInt());
            producto.setPrecioUnitario(itemJson.get("precioUnitario").getAsDouble());
            producto.setSubtotal(itemJson.get("subtotal").getAsDouble());
            productos[i] = producto;
        }
        pedido.setProductos(productos);
        
        // 2.6 Totales
        Totales totales = new Totales();
        totales.setSubtotal(jsonMarketplace.get("montoTotal").getAsDouble());
        totales.setCostoEnvio(jsonMarketplace.get("costoEnvio").getAsDouble());
        totales.setComision(jsonMarketplace.get("comisionMarketplace").getAsDouble());
        totales.setImpuesto(0.0);
        
        double totalNeto = totales.getSubtotal() + totales.getCostoEnvio();
        totales.setTotalNeto(totalNeto);
        totales.setMoneda("CLP");
        pedido.setTotales(totales);
        
        // 3. Serializar a JSON canónico
        String jsonCanonico = gson.toJson(pedido);
        
        System.out.println("  ✓ Transformación completada");
        return new Mensaje(jsonCanonico);
    }
}
