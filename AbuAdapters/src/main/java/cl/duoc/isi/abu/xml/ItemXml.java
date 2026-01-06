package cl.duoc.isi.abu.xml;

import jakarta.xml.bind.annotation.*;

@XmlRootElement(name = "item")
@XmlAccessorType(XmlAccessType.FIELD)
public class ItemXml {
    
    @XmlElement(name = "producto")
    private ProductoXml producto;
    
    private int cantidad;

    public ProductoXml getProducto() {
        return producto;
    }

    public void setProducto(ProductoXml producto) {
        this.producto = producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }
}
