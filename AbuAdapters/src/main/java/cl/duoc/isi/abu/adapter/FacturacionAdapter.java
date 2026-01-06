package cl.duoc.isi.abu.adapter;

import cl.duoc.isi.abu.modelo.PedidoCanonico;
import com.google.gson.Gson;
import javax.jms.*;

import javax.naming.Context;
import javax.naming.InitialContext;
import java.time.LocalDateTime;

/**
 * Adapter para Facturación - Implementa el patrón Messaging Endpoint
 *
 * Responsabilidades:
 * 1. Suscribirse al tópico abu_pedidos (con suscripción durable)
 * 2. Recibir mensajes en formato JSON canónico
 * 3. Invocar servicio SOAP de Facturación para registrar la venta
 * 4. Manejar respuestas y errores
 */
public class FacturacionAdapter {
    private static final Gson gson = new Gson();
    private static final String CLIENT_ID = "FacturacionAdapter-abu";
    private static final String SUBSCRIPTION_NAME = "facturacion-pedidos-subscription";

    public static void main(String[] args) {
        FacturacionAdapter adapter = new FacturacionAdapter();
        adapter.iniciar();
    }

    public void iniciar() {
        System.out.println("=== FacturacionAdapter iniciado ===");
        System.out.println("Patrón EIP: Messaging Endpoint + Content Enricher (consume tópico)");
        System.out.println("Suscripción durable: " + SUBSCRIPTION_NAME + "\n");

        try {
            // 1. Conectar a ActiveMQ Artemis
            Context context = new InitialContext();
            ConnectionFactory cf = (ConnectionFactory) context.lookup("ConnectionFactory");
            Topic topic = (Topic) context.lookup("pedidos");

            // Crear conexión con cliente ID para suscripción durable
            Connection connection = cf.createConnection();
            connection.setClientID(CLIENT_ID);

            Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);

            // 2. Crear suscripción durable al tópico
            MessageConsumer consumer = session.createDurableSubscriber(topic, SUBSCRIPTION_NAME);

            System.out.println("✓ Suscripción durable creada");
            System.out.println("✓ Escuchando tópico: abu_pedidos\n");

            // 3. Configurar listener asíncrono
            consumer.setMessageListener(jmsMessage -> {
                try {
                    TextMessage textMessage = (TextMessage) jmsMessage;
                    String jsonCanonico = textMessage.getText();
                    String origen = textMessage.getStringProperty("origen");

                    System.out.println("\n[" + LocalDateTime.now() + "] Mensaje recibido de abu_pedidos");
                    System.out.println("  Origen: " + origen);

                    // 4. Deserializar JSON canónico
                    PedidoCanonico pedido = gson.fromJson(jsonCanonico, PedidoCanonico.class);

                    System.out.println("  Pedido ID: " + pedido.getMetadatos().getPedidoId());
                    System.out.println("  Cliente: " + pedido.getCliente().getNombre() + " " + pedido.getCliente().getApellido());
                    System.out.println("  Total: $" + pedido.getTotales().getTotalNeto() + " " + pedido.getTotales().getMoneda());

                    // 5. Invocar servicio SOAP de Facturación (simulado)
                    invocarFacturacionSOAP(pedido);

                    System.out.println("  ✓ Facturación completada\n");

                } catch (Exception e) {
                    System.err.println("Error procesando mensaje: " + e.getMessage());
                    e.printStackTrace();
                }
            });

            // Iniciar recepción de mensajes
            connection.start();

            System.out.println("✓ Esperando mensajes... (Ctrl+C para salir)\n");

            // Mantener aplicación ejecutándose
            Thread.currentThread().join();

        } catch (Exception e) {
            System.err.println("Error fatal: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Simula la invocación del servicio SOAP de Facturación
     * En producción, esto sería una llamada real al web service SOAP
     */
    private void invocarFacturacionSOAP(PedidoCanonico pedido) {
        System.out.println("  → Invocando servicio SOAP de Facturación...");

        try {
            // Simular delay de procesamiento SOAP
            Thread.sleep(500);

            // Simulación de respuesta SOAP exitosa
            System.out.println("  ✓ Respuesta SOAP recibida:");
            System.out.println("    - Factura generada: F-2026-" + pedido.getMetadatos().getPedidoId().substring(0, 8).toUpperCase());
            System.out.println("    - RUT Cliente: " + pedido.getCliente().getIdentificacion());
            System.out.println("    - Monto: $" + pedido.getTotales().getTotalNeto());
            System.out.println("    - Estado: FACTURADA");

        } catch (InterruptedException e) {
            System.err.println("Error en facturación: " + e.getMessage());
        }
    }
}
