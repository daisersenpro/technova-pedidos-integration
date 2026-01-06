package cl.duoc.isi.abu.modelo;

public class Contacto {
    private String email;
    private String telefono;

    public Contacto() {}

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    @Override
    public String toString() {
        return "Contacto{" +
                "email='" + email + '\'' +
                ", telefono='" + telefono + '\'' +
                '}';
    }
}
