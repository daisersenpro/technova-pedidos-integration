package cl.iplacex.tiendaweb.ext.carrito.observer;

import cl.iplacex.tiendaweb.ext.carrito.domain.LineaPedidoImpl;
import cl.iplacex.tiendaweb.ext.carrito.domain.Pedido;
import cl.iplacex.tiendaweb.ext.carrito.event.PedidoCompletadoEvent;
import jakarta.jms.*;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import javax.naming.Context;
import javax.naming.InitialContext;
import java.io.StringWriter;

/**
 * Listener que implementa el patrón Message Endpoint
 * Publica pedidos en ActiveMQ Artemis cuando se completan
 */
@Component
public class PedidoCompletadoListener {
    private final Logger logger = LoggerFactory.getLogger(PedidoCompletadoListener.class);

    @EventListener
    public void gestionarPedidoCompletado(PedidoCompletadoEvent event) {
        var pedido = event.getPedido();
        try {
            // 1. Serializar a XML
            JAXBContext context = JAXBContext.newInstance(Pedido.class, LineaPedidoImpl.class);
            Marshaller marshaller = context.createMarshaller();
            marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
            StringWriter writer = new StringWriter();
            marshaller.marshal(pedido, writer);
            var xml = writer.toString();
            
            logger.info("Pedido recibido: {}", xml);
            
            // 2. Publicar en ActiveMQ Artemis (Message Endpoint Pattern)
            publicarEnActiveMQ(xml);
            
            logger.info("✓ Pedido publicado en abu_web_pedidos");
            
        } catch (Exception e) {
            logger.error("Error al procesar pedido", e);
        }
    }
    
    private void publicarEnActiveMQ(String xmlPedido) throws Exception {
        Context jndiContext = new InitialContext();
        ConnectionFactory cf = (ConnectionFactory) jndiContext.lookup("ConnectionFactory");
        Queue queue = (Queue) jndiContext.lookup("web_pedidos");
        
        try (Connection connection = cf.createConnection();
             Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
             MessageProducer producer = session.createProducer(queue)) {
            
            TextMessage mensaje = session.createTextMessage(xmlPedido);
            mensaje.setStringProperty("origen", "web");
            producer.send(mensaje);
        }
    }
}
