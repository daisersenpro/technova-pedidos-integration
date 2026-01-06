package cl.duoc.isi.abu.modelo;

import java.time.LocalDateTime;

public class Metadatos {
    private LocalDateTime fechaPedido;
    private String origen; // "web" o "marketplace"
    private String estado; // "pendiente", "procesado", etc.
    private String pedidoId;

    public Metadatos() {}

    public LocalDateTime getFechaPedido() {
        return fechaPedido;
    }

    public void setFechaPedido(LocalDateTime fechaPedido) {
        this.fechaPedido = fechaPedido;
    }

    public String getOrigen() {
        return origen;
    }

    public void setOrigen(String origen) {
        this.origen = origen;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getPedidoId() {
        return pedidoId;
    }

    public void setPedidoId(String pedidoId) {
        this.pedidoId = pedidoId;
    }

    @Override
    public String toString() {
        return "Metadatos{" +
                "fechaPedido=" + fechaPedido +
                ", origen='" + origen + '\'' +
                ", pedidoId='" + pedidoId + '\'' +
                '}';
    }
}
