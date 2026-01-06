package cl.duoc.isi.abu.translator;

import cl.duoc.isi.abu.modelo.*;
import cl.duoc.isi.abu.pipeline.Mensaje;
import cl.duoc.isi.abu.pipeline.Procesador;
import cl.duoc.isi.abu.xml.*;
import com.google.gson.Gson;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.Unmarshaller;

import java.io.StringReader;
import java.util.UUID;

/**
 * Message Translator - Transforma XML de TiendaWeb a formato canónico
 * 
 * Entrada: XML de TiendaWeb
 * Salida: JSON Canónico
 */
public class WebTranslator implements Procesador {
    private static final Gson gson = new Gson();
    private static final JAXBContext jaxbContext;

    static {
        try {
            jaxbContext = JAXBContext.newInstance(PedidoXml.class, ItemXml.class, ProductoXml.class);
        } catch (Exception e) {
            throw new RuntimeException("Error inicializando JAXB", e);
        }
    }

    @Override
    public Mensaje procesar(Mensaje mensaje) throws Exception {
        System.out.println("  [WebTranslator] Transformando XML TiendaWeb → JSON Canónico");
        
        // 1. Deserializar XML
        Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();
        StringReader reader = new StringReader(mensaje.getContenido());
        PedidoXml pedidoXml = (PedidoXml) unmarshaller.unmarshal(reader);
        
        // 2. Crear modelo canónico
        PedidoCanonico pedido = new PedidoCanonico();
        
        // 2.1 Metadatos
        Metadatos metadatos = new Metadatos();
        metadatos.setPedidoId(UUID.randomUUID().toString());
        metadatos.setOrigen("web");
        metadatos.setEstado("pendiente");
        metadatos.setFechaPedido(pedidoXml.getFecha());
        pedido.setMetadatos(metadatos);
        
        // 2.2 Cliente (parsear nombre completo)
        String nombreCompleto = pedidoXml.getComprador().getNombre();
        String[] partes = nombreCompleto.split(" ", 2);
        
        Cliente cliente = new Cliente();
        cliente.setNombre(partes[0]);
        cliente.setApellido(partes.length > 1 ? partes[1] : "");
        cliente.setTipoIdentificacion("RUT");
        cliente.setIdentificacion(pedidoXml.getComprador().getRut());
        pedido.setCliente(cliente);
        
        // 2.3 Dirección (parsear dirección completa)
        String direccionCompleta = pedidoXml.getDireccionDespacho().getCalleYNumero();
        String[] partesDir = direccionCompleta.split(" ", 2);
        
        Direccion direccion = new Direccion();
        direccion.setCalle(partesDir.length > 1 ? partesDir[1] : direccionCompleta);
        direccion.setNumero(partesDir.length > 0 ? partesDir[0] : "");
        direccion.setComuna(pedidoXml.getDireccionDespacho().getComuna());
        direccion.setCiudad("Santiago");
        direccion.setPais("Chile");
        pedido.setDireccion(direccion);
        
        // 2.4 Contacto
        Contacto contacto = new Contacto();
        contacto.setEmail("");
        contacto.setTelefono(pedidoXml.getComprador().getTelefono());
        pedido.setContacto(contacto);
        
        // 2.5 Productos
        Producto[] productos = new Producto[pedidoXml.getItems().size()];
        double subtotalCalculado = 0.0;
        for (int i = 0; i < pedidoXml.getItems().size(); i++) {
            ItemXml itemXml = pedidoXml.getItems().get(i);
            Producto producto = new Producto();
            producto.setNombre(itemXml.getProducto().getNombre());
            producto.setCantidad(itemXml.getCantidad());
            producto.setPrecioUnitario(itemXml.getProducto().getPrecioLista());
            double subtotal = itemXml.getProducto().getPrecioLista() * itemXml.getCantidad();
            producto.setSubtotal(subtotal);
            subtotalCalculado += subtotal;
            productos[i] = producto;
        }
        pedido.setProductos(productos);
        
        // 2.6 Totales
        Totales totales = new Totales();
        Long totalXml = pedidoXml.getTotal();
        double subtotal = totalXml != null ? totalXml.doubleValue() : subtotalCalculado; // fallback si el XML no trae total
        totales.setSubtotal(subtotal);
        totales.setCostoEnvio(0.0);
        totales.setComision(0.0);
        totales.setImpuesto(0.0);
        totales.setTotalNeto(subtotal);
        totales.setMoneda("CLP");
        pedido.setTotales(totales);
        
        // 3. Serializar a JSON canónico
        String jsonCanonico = gson.toJson(pedido);
        
        System.out.println("  ✓ Transformación completada");
        return new Mensaje(jsonCanonico);
    }
}
