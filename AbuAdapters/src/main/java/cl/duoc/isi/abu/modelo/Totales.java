package cl.duoc.isi.abu.modelo;

public class Totales {
    private double subtotal;
    private double costoEnvio;
    private double comision;
    private double impuesto;
    private double totalNeto;
    private String moneda;

    public Totales() {}

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public double getCostoEnvio() {
        return costoEnvio;
    }

    public void setCostoEnvio(double costoEnvio) {
        this.costoEnvio = costoEnvio;
    }

    public double getComision() {
        return comision;
    }

    public void setComision(double comision) {
        this.comision = comision;
    }

    public double getImpuesto() {
        return impuesto;
    }

    public void setImpuesto(double impuesto) {
        this.impuesto = impuesto;
    }

    public double getTotalNeto() {
        return totalNeto;
    }

    public void setTotalNeto(double totalNeto) {
        this.totalNeto = totalNeto;
    }

    public String getMoneda() {
        return moneda;
    }

    public void setMoneda(String moneda) {
        this.moneda = moneda;
    }

    @Override
    public String toString() {
        return "Totales{" +
                "subtotal=" + subtotal +
                ", costoEnvio=" + costoEnvio +
                ", totalNeto=" + totalNeto +
                ", moneda='" + moneda + '\'' +
                '}';
    }
}
