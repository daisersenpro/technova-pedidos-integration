package cl.duoc.isi.abu.consumer;

import cl.duoc.isi.abu.pipeline.Mensaje;
import cl.duoc.isi.abu.pipeline.Tuberia;
import cl.duoc.isi.abu.translator.MarketplaceTranslator;
import javax.jms.*;

import javax.naming.Context;
import javax.naming.InitialContext;

/**
 * Consumidor que procesa pedidos de Marketplace
 * Aplica el patrón Message Translator usando pipeline
 */
public class MarketplaceConsumer {
    
    public static void main(String[] args) throws Exception {
        System.out.println("=== MarketplaceConsumer iniciado ===");
        System.out.println("Patrón EIP: Message Translator");
        System.out.println("Escuchando cola: abu_mkp_pedidos\n");
        
        // 1. Configurar pipeline con el translator
        Tuberia tuberia = new Tuberia();
        tuberia.agregarProcesador(new MarketplaceTranslator());
        
        // 2. Conectar a ActiveMQ Artemis
        Context context = new InitialContext();
        ConnectionFactory cf = (ConnectionFactory) context.lookup("ConnectionFactory");
        Queue queueOrigen = (Queue) context.lookup("mkp_pedidos");
        Topic topicDestino = (Topic) context.lookup("pedidos");
        
        Connection connection = cf.createConnection();
        Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
        
        MessageConsumer consumer = session.createConsumer(queueOrigen);
        MessageProducer producer = session.createProducer(topicDestino);
        
        // 3. Configurar listener asíncrono
        consumer.setMessageListener(jmsMessage -> {
            try {
                TextMessage textMessage = (TextMessage) jmsMessage;
                String contenido = textMessage.getText();
                
                System.out.println("\n[" + java.time.LocalDateTime.now() + "] Mensaje recibido de abu_mkp_pedidos");
                System.out.println("  Pedido ID: " + textMessage.getStringProperty("pedidoId"));
                
                // 4. Ejecutar pipeline (traducción)
                Mensaje mensajeEntrada = new Mensaje(contenido);
                Mensaje mensajeSalida = tuberia.ejecutar(mensajeEntrada);
                
                // 5. Publicar en tópico canónico
                TextMessage mensajeCanónico = session.createTextMessage(mensajeSalida.getContenido());
                mensajeCanónico.setStringProperty("origen", "marketplace");
                producer.send(mensajeCanónico);
                
                System.out.println("  ✓ Publicado en abu_pedidos (formato canónico)\n");
                
            } catch (Exception e) {
                System.err.println("Error procesando mensaje: " + e.getMessage());
                e.printStackTrace();
            }
        });
        
        connection.start();
        
        System.out.println("✓ Esperando mensajes... (Ctrl+C para salir)\n");
        
        // Mantener aplicación ejecutándose
        Thread.currentThread().join();
    }
}
