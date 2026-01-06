package cl.duoc.isi.abu.pipeline;

import java.util.HashMap;
import java.util.Map;

/**
 * Encapsula el contenido del mensaje y sus metadatos
 * Permite procesar mensajes sin acoplamiento directo con JMS
 */
public class Mensaje {
    private String contenido;
    private Map<String, Object> propiedades;

    public Mensaje(String contenido) {
        this.contenido = contenido;
        this.propiedades = new HashMap<>();
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public Map<String, Object> getPropiedades() {
        return propiedades;
    }

    public void agregarPropiedad(String clave, Object valor) {
        this.propiedades.put(clave, valor);
    }

    public Object obtenerPropiedad(String clave) {
        return this.propiedades.get(clave);
    }

    @Override
    public String toString() {
        return "Mensaje{" +
                "contenido='" + contenido + '\'' +
                ", propiedades=" + propiedades +
                '}';
    }
}
