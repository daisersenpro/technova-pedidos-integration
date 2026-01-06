package cl.duoc.isi.abu.xml;

import jakarta.xml.bind.annotation.*;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Mapeo JAXB del XML de TiendaWeb
 */
@XmlRootElement(name = "pedido")
@XmlAccessorType(XmlAccessType.FIELD)
public class PedidoXml {
    
    @XmlJavaTypeAdapter(LocalDateTimeAdapter.class)
    private LocalDateTime fecha;
    
    @XmlElementWrapper(name = "items")
    @XmlElement(name = "item")
    private List<ItemXml> items;
    
    private CompradorXml comprador;
    private DireccionXml direccionDespacho;
    
    @XmlElement
    private Long total;

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public List<ItemXml> getItems() {
        return items;
    }

    public void setItems(List<ItemXml> items) {
        this.items = items;
    }

    public CompradorXml getComprador() {
        return comprador;
    }

    public void setComprador(CompradorXml comprador) {
        this.comprador = comprador;
    }

    public DireccionXml getDireccionDespacho() {
        return direccionDespacho;
    }

    public void setDireccionDespacho(DireccionXml direccionDespacho) {
        this.direccionDespacho = direccionDespacho;
    }

    public Long getTotal() {
        return total;
    }

    public void setTotal(Long total) {
        this.total = total;
    }
}
