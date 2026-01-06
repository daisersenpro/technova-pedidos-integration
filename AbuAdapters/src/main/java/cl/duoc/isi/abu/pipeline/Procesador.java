package cl.duoc.isi.abu.pipeline;

/**
 * Contrato para cualquier etapa del flujo de procesamiento
 * (traducción, enriquecimiento, validación, etc.)
 */
public interface Procesador {
    /**
     * Procesa el mensaje y retorna el resultado
     * @param mensaje El mensaje a procesar
     * @return El mensaje procesado
     * @throws Exception Si ocurre un error durante el procesamiento
     */
    Mensaje procesar(Mensaje mensaje) throws Exception;
}
