package cl.duoc.isi.abu;

import cl.duoc.isi.abu.adapter.MarketplaceAdapter;

public class Main {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Uso: java ... Main <adapter>");
            System.out.println("Adaptadores disponibles:");
            System.out.println("  - MarketplaceAdapter");
            System.out.println("  - WebConsumer");
            System.out.println("  - MarketplaceConsumer");
            System.out.println("  - FacturacionAdapter");
            return;
        }
        
        String adapter = args[0];
        
        try {
            switch (adapter) {
                case "MarketplaceAdapter" -> {
                    MarketplaceAdapter ma = new MarketplaceAdapter();
                    ma.iniciar();
                }
                case "WebConsumer" -> {
                    cl.duoc.isi.abu.consumer.WebConsumer.main(new String[]{});
                }
                case "MarketplaceConsumer" -> {
                    cl.duoc.isi.abu.consumer.MarketplaceConsumer.main(new String[]{});
                }
                case "FacturacionAdapter" -> {
                    cl.duoc.isi.abu.adapter.FacturacionAdapter.main(new String[]{});
                }
                default -> System.out.println("Adaptador desconocido: " + adapter);
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
