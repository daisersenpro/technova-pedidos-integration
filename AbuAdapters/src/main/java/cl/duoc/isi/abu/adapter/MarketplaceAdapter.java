package cl.duoc.isi.abu.adapter;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import javax.jms.*;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.io.entity.EntityUtils;

import javax.naming.Context;
import javax.naming.InitialContext;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Adapter para Marketplace - Implementa el patrón Content Enricher
 * 
 * Responsabilidades:
 * 1. Consultar /orders/today del servicio Marketplace
 * 2. Para cada pedido: invocar /orders/{id}/shipping-cost
 * 3. Enriquecer el pedido con el costo de envío
 * 4. Publicar mensaje enriquecido en abu_mkp_pedidos
 */
public class MarketplaceAdapter {
    private static final String MARKETPLACE_URL = "http://localhost:8091";
    private static final Gson gson = new Gson();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    public static void main(String[] args) {
        MarketplaceAdapter adapter = new MarketplaceAdapter();
        adapter.iniciar();
    }

    public void iniciar() {
        System.out.println("=== MarketplaceAdapter iniciado ===");
        System.out.println("Patrón EIP: Content Enricher");
        System.out.println("Consultando Marketplace cada 30 segundos...\n");

        // Programar consulta periódica cada 30 segundos
        scheduler.scheduleAtFixedRate(() -> {
            try {
                procesarPedidosMarketplace();
            } catch (Exception e) {
                System.err.println("Error al procesar pedidos: " + e.getMessage());
                e.printStackTrace();
            }
        }, 0, 30, TimeUnit.SECONDS);

        // Mantener aplicación ejecutándose
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\n=== MarketplaceAdapter detenido ===");
            scheduler.shutdown();
        }));
    }

    private void procesarPedidosMarketplace() throws Exception {
        System.out.println("[" + java.time.LocalDateTime.now() + "] Consultando /orders/today...");
        
        // 1. Obtener pedidos del día desde Marketplace
        JsonArray pedidos = consultarPedidosDelDia();
        System.out.println("✓ Encontrados " + pedidos.size() + " pedidos");

        if (pedidos.size() == 0) {
            return;
        }

        // 2. Conectar a ActiveMQ Artemis
        Context context = new InitialContext();
        ConnectionFactory cf = (ConnectionFactory) context.lookup("ConnectionFactory");
        Queue queue = (Queue) context.lookup("mkp_pedidos");

        try (Connection connection = cf.createConnection();
             Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
             MessageProducer producer = session.createProducer(queue)) {

            // 3. Procesar cada pedido
            for (JsonElement elemento : pedidos) {
                JsonObject pedido = elemento.getAsJsonObject();
                String pedidoId = pedido.get("id").getAsString();

                // 4. Enriquecer con costo de envío (Content Enricher Pattern)
                double costoEnvio = consultarCostoEnvio(pedidoId);
                pedido.addProperty("costoEnvio", costoEnvio);

                System.out.println("  → Enriquecido pedido " + pedidoId + " con costoEnvio: $" + costoEnvio);

                // 5. Publicar mensaje enriquecido
                TextMessage mensaje = session.createTextMessage(gson.toJson(pedido));
                mensaje.setStringProperty("origen", "marketplace");
                mensaje.setStringProperty("pedidoId", pedidoId);
                producer.send(mensaje);

                System.out.println("  ✓ Publicado en abu_mkp_pedidos");
            }

            System.out.println("✓ Procesamiento completado\n");
        }
    }

    /**
     * Consulta GET /orders/today
     * @return JsonArray con los pedidos del día
     */
    private JsonArray consultarPedidosDelDia() throws Exception {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpGet request = new HttpGet(MARKETPLACE_URL + "/orders/today");
            
            try (CloseableHttpResponse response = httpClient.execute(request)) {
                String json = EntityUtils.toString(response.getEntity());
                return gson.fromJson(json, JsonArray.class);
            }
        }
    }

    /**
     * Consulta GET /orders/{id}/shipping-cost
     * @param pedidoId ID del pedido
     * @return Costo de envío
     */
    private double consultarCostoEnvio(String pedidoId) throws Exception {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpGet request = new HttpGet(MARKETPLACE_URL + "/orders/" + pedidoId + "/shipping-cost");
            
            try (CloseableHttpResponse response = httpClient.execute(request)) {
                String json = EntityUtils.toString(response.getEntity());
                JsonObject resultado = gson.fromJson(json, JsonObject.class);
                return resultado.get("shippingCost").getAsDouble();
            }
        }
    }
}
