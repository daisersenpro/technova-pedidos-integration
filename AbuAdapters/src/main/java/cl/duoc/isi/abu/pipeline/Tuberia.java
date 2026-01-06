package cl.duoc.isi.abu.pipeline;

import java.util.ArrayList;
import java.util.List;

/**
 * Coordina la ejecución secuencial de múltiples procesadores
 * Permite componer fácilmente distintos flujos de integración
 */
public class Tuberia {
    private List<Procesador> procesadores;

    public Tuberia() {
        this.procesadores = new ArrayList<>();
    }

    /**
     * Agrega un procesador al final de la tubería
     */
    public Tuberia agregarProcesador(Procesador procesador) {
        this.procesadores.add(procesador);
        return this;
    }

    /**
     * Ejecuta todos los procesadores en secuencia
     * @param mensajeInicial El mensaje de entrada
     * @return El mensaje final después de todos los procesamientos
     * @throws Exception Si algún procesador falla
     */
    public Mensaje ejecutar(Mensaje mensajeInicial) throws Exception {
        Mensaje resultado = mensajeInicial;
        
        for (Procesador procesador : procesadores) {
            resultado = procesador.procesar(resultado);
        }
        
        return resultado;
    }

    @Override
    public String toString() {
        return "Tuberia con " + procesadores.size() + " procesadores";
    }
}
