package cl.duoc.isi.abu.modelo;

import java.time.LocalDateTime;

/**
 * Modelo Canónico - Pedido unificado
 * Representa el formato estándar para pedidos de todas las fuentes (Web, Marketplace, otros)
 */
public class PedidoCanonico {
    private Metadatos metadatos;
    private Cliente cliente;
    private Direccion direccion;
    private Contacto contacto;
    private Producto[] productos;
    private Totales totales;

    // Constructors
    public PedidoCanonico() {}

    // Getters and Setters
    public Metadatos getMetadatos() {
        return metadatos;
    }

    public void setMetadatos(Metadatos metadatos) {
        this.metadatos = metadatos;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Direccion getDireccion() {
        return direccion;
    }

    public void setDireccion(Direccion direccion) {
        this.direccion = direccion;
    }

    public Contacto getContacto() {
        return contacto;
    }

    public void setContacto(Contacto contacto) {
        this.contacto = contacto;
    }

    public Producto[] getProductos() {
        return productos;
    }

    public void setProductos(Producto[] productos) {
        this.productos = productos;
    }

    public Totales getTotales() {
        return totales;
    }

    public void setTotales(Totales totales) {
        this.totales = totales;
    }

    @Override
    public String toString() {
        return "PedidoCanonico{" +
                "metadatos=" + metadatos +
                ", cliente=" + cliente +
                ", totales=" + totales +
                '}';
    }
}
