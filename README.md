# TechNova SpA - Sistema de Integración de Pedidos

**Alumno:** Anyelo Bustops Galdames  
**Asignatura:** Integración de Sistemas Informáticos  
**Evaluación:** Taller 2 - Implementación de Patrones EIP

---

## 📋 Descripción del Sistema

Este proyecto implementa una solución de integración empresarial para TechNova SpA utilizando **Apache ActiveMQ Artemis** como broker de mensajería y **Jakarta Messaging 3.1** como API de mensajería.

El sistema integra pedidos de 3 fuentes diferentes:
1. **TiendaWeb** - Tienda online (XML)
2. **Marketplace** - Plataforma externa (JSON)
3. **Facturación** - Sistema SOAP (pendiente de implementación)

Todos los pedidos se transforman a un **modelo canónico en JSON** y se distribuyen a sistemas internos mediante un **topic** centralizado.

---

## 🏗️ Arquitectura de la Solución

```
┌─────────────┐
│  TiendaWeb  │──XML──→ abu_web_pedidos (Queue)
└─────────────┘              │
                             ↓
                      ┌──────────────┐
                      │ WebTranslator│ (Message Translator)
                      └──────────────┘
                             │
                             ↓
┌──────────────┐                        ┌────────────────┐
│ Marketplace  │                        │   abu_pedidos  │
│   Adapter    │ (Content Enricher)     │     (Topic)    │
└──────────────┘                        └────────────────┘
       │                                        │
       ↓                                        ↓
abu_mkp_pedidos (Queue)               ┌─────────────────┐
       │                              │ Facturación     │
       ↓                              │ Bodega          │
┌──────────────────┐                  │ Notificaciones  │
│ MkpTranslator    │                  │ Analytics       │
└──────────────────┘                  └─────────────────┘
       │
       └──→ JSON Canónico ──→ abu_pedidos (Topic)
```

---

## 🎯 Patrones EIP Implementados

### 1. **Channel Adapter** (MarketplaceAdapter)
- **Ubicación:** `AbuAdapters/src/main/java/cl/duoc/isi/abu/adapter/MarketplaceAdapter.java`
- **Función:** Consulta el servicio REST de Marketplace cada 30 segundos
- **Responsabilidades:**
  - Obtener pedidos del día (`/orders/today`)
  - Enriquecer con costo de envío (Content Enricher)
  - Publicar en `abu_mkp_pedidos`

### 2. **Message Translator** (WebTranslator)
- **Ubicación:** `AbuAdapters/src/main/java/cl/duoc/isi/abu/translator/WebTranslator.java`
- **Función:** Transforma XML de TiendaWeb → JSON Canónico
- **Características:**
  - Deserializa XML con JAXB
  - Normaliza campos (nombre, dirección)
  - Genera JSON canónico

### 3. **Message Translator** (MarketplaceTranslator)
- **Ubicación:** `AbuAdapters/src/main/java/cl/duoc/isi/abu/translator/MarketplaceTranslator.java`
- **Función:** Transforma JSON Marketplace → JSON Canónico
- **Características:**
  - Mapea campos específicos del Marketplace
  - Unifica estructura con modelo canónico

### 4. **Content Enricher** (MarketplaceAdapter)
- **Función:** Enriquece pedidos con información externa
- **Proceso:**
  1. Recibe pedido base de Marketplace
  2. Consulta `/orders/{id}/shipping-cost`
  3. Agrega `costoEnvio` al mensaje
  4. Publica pedido enriquecido

### 5. **Message Endpoint** (PedidoCompletadoListener)
- **Ubicación:** `TiendaWeb/src/main/java/.../observer/PedidoCompletadoListener.java`
- **Función:** Integra TiendaWeb con ActiveMQ Artemis
- **Características:**
  - Escucha evento de Spring (`PedidoCompletadoEvent`)
  - Serializa pedido a XML con JAXB
  - Publica en `abu_web_pedidos`

---

## 📦 Estructura del Proyecto

```
insi-eva2/
├── TiendaWeb/                     # Aplicación Spring Boot
│   ├── src/main/java/
│   │   └── cl/iplacex/tiendaweb/
│   │       └── ext/carrito/observer/
│   │           └── PedidoCompletadoListener.java  ← Message Endpoint
│   ├── src/main/resources/
│   │   ├── jndi.properties        ← Configuración ActiveMQ
│   │   └── application.properties
│   └── build.gradle.kts
│
├── Marketplace/                   # Servicio Quarkus (REST)
│   └── marketplace-1.0.0-runner.jar
│
├── AbuAdapters/                   # Proyecto principal de integración
│   ├── src/main/java/cl/duoc/isi/abu/
│   │   ├── adapter/
│   │   │   └── MarketplaceAdapter.java      ← Content Enricher
│   │   ├── translator/
│   │   │   ├── WebTranslator.java           ← XML → JSON
│   │   │   └── MarketplaceTranslator.java   ← JSON → JSON Canónico
│   │   ├── consumer/
│   │   │   ├── WebConsumer.java
│   │   │   └── MarketplaceConsumer.java
│   │   ├── modelo/                          ← Modelo Canónico
│   │   │   ├── PedidoCanonico.java
│   │   │   ├── Metadatos.java
│   │   │   ├── Cliente.java
│   │   │   ├── Direccion.java
│   │   │   ├── Contacto.java
│   │   │   ├── Producto.java
│   │   │   └── Totales.java
│   │   ├── xml/                             ← Modelos JAXB
│   │   │   ├── PedidoXml.java
│   │   │   ├── CompradorXml.java
│   │   │   ├── DireccionXml.java
│   │   │   ├── ItemXml.java
│   │   │   ├── ProductoXml.java
│   │   │   └── LocalDateTimeAdapter.java
│   │   └── pipeline/                        ← Framework Pipeline
│   │       ├── Mensaje.java
│   │       ├── Procesador.java
│   │       └── Tuberia.java
│   ├── src/main/resources/
│   │   └── jndi.properties
│   ├── build.gradle
│   └── settings.gradle
│
└── README.md  ← Este archivo
```

---

## 🚀 Instalación y Configuración

### Requisitos Previos

- **Java 21** (Microsoft OpenJDK 21.0.9)
- **Apache ActiveMQ Artemis 2.31.2**
- **Gradle 8.5+**

### 1. Configurar Apache ActiveMQ Artemis

#### 1.1. Crear instancia del broker

```powershell
cd F:\
.\apache-artemis-2.31.2\bin\artemis.cmd create artemis-broker
```

Datos de configuración:
- Usuario: `admin`
- Contraseña: `admin`
- Allow Anonymous: `N`

#### 1.2. Configurar canales

Editar `F:\artemis-broker\etc\broker.xml` y agregar dentro de `<addresses>`:

```xml
<!-- Canales Anyelo Bustops Galdames (abu_*) -->
<address name="abu_web_pedidos">
    <anycast>
        <queue name="abu_web_pedidos" />
    </anycast>
</address>

<address name="abu_mkp_pedidos">
    <anycast>
        <queue name="abu_mkp_pedidos" />
    </anycast>
</address>

<address name="abu_pedidos">
    <multicast />
</address>
```

#### 1.3. Iniciar el broker

```powershell
cd F:\artemis-broker\bin
.\artemis.cmd run
```

**Verificar consola:** http://localhost:8161/console (admin/admin)

---

### 2. Iniciar Marketplace

```powershell
cd "F:\...\insi-eva2\Marketplace"
java -jar marketplace-1.0.0-runner.jar
```

**Verificar endpoints:**
- http://localhost:8091/orders/today
- http://localhost:8091/orders/{id}/shipping-cost

---

### 3. Compilar AbuAdapters

```powershell
cd "F:\...\insi-eva2\AbuAdapters"
.\gradlew.bat clean build
```

---

### 4. Iniciar TiendaWeb

```powershell
cd "F:\...\insi-eva2\TiendaWeb"
.\gradlew.bat bootRun
```

**Acceder:** http://localhost:8092

---

## 🧪 Ejecución del Sistema Completo

### Paso 1: Iniciar componentes de infraestructura

#### Terminal 1: ActiveMQ Artemis
```powershell
cd F:\artemis-broker\bin
.\artemis.cmd run
```

#### Terminal 2: Marketplace Service
```powershell
cd "F:\...\Marketplace"
java -jar marketplace-1.0.0-runner.jar
```

---

### Paso 2: Iniciar Adapters y Translators

#### Terminal 3: MarketplaceAdapter (Content Enricher)
```powershell
cd "F:\...\AbuAdapters"
.\gradlew.bat run --args='cl.duoc.isi.abu.adapter.MarketplaceAdapter'
```

#### Terminal 4: MarketplaceConsumer (Translator)
```powershell
cd "F:\...\AbuAdapters"
.\gradlew.bat run --args='cl.duoc.isi.abu.consumer.MarketplaceConsumer'
```

#### Terminal 5: WebConsumer (Translator)
```powershell
cd "F:\...\AbuAdapters"
.\gradlew.bat run --args='cl.duoc.isi.abu.consumer.WebConsumer'
```

---

### Paso 3: Iniciar aplicación Web

#### Terminal 6: TiendaWeb
```powershell
cd "F:\...\TiendaWeb"
.\gradlew.bat bootRun
```

---

### Paso 4: Generar pedidos de prueba

#### Opción A: Pedido desde TiendaWeb

1. Abrir: http://localhost:8092
2. Agregar productos al carrito
3. Completar formulario:
   - **Nombre:** Anyelo
   - **RUT:** 16631942-0
   - **Teléfono:** 949728928
   - **Comuna:** Santiago
   - **Dirección:** Calama 150
4. Click "Comprar"

**Resultado esperado:**
```
[Terminal 6 - TiendaWeb]
INFO  ...PedidoCompletadoListener : Pedido recibido: <pedido>...
INFO  ...PedidoCompletadoListener : ✓ Pedido publicado en abu_web_pedidos

[Terminal 5 - WebConsumer]
[2026-01-05T...] Mensaje recibido de abu_web_pedidos
  [WebTranslator] Transformando XML TiendaWeb → JSON Canónico
  ✓ Transformación completada
  ✓ Publicado en abu_pedidos (formato canónico)
```

#### Opción B: Pedidos automáticos desde Marketplace

El `MarketplaceAdapter` consulta automáticamente cada 30 segundos.

**Resultado esperado:**
```
[Terminal 3 - MarketplaceAdapter]
[2026-01-05T...] Consultando /orders/today...
✓ Encontrados 15 pedidos
  → Enriquecido pedido 14a8193a-... con costoEnvio: $5500.0
  ✓ Publicado en abu_mkp_pedidos
...
✓ Procesamiento completado

[Terminal 4 - MarketplaceConsumer]
[2026-01-05T...] Mensaje recibido de abu_mkp_pedidos
  Pedido ID: 14a8193a-4b48-4051-b36a-f6e017d70036
  [MarketplaceTranslator] Transformando JSON Marketplace → JSON Canónico
  ✓ Transformación completada
  ✓ Publicado en abu_pedidos (formato canónico)
```

---

## 📊 Verificación de Mensajes

### Consola Web de ActiveMQ

1. Acceder: http://localhost:8161/console
2. Login: `admin` / `admin`
3. Navegar a: **Artemis → Addresses**
4. Verificar:
   - `abu_web_pedidos` (Queue) - Mensajes XML
   - `abu_mkp_pedidos` (Queue) - Mensajes JSON enriquecidos
   - `abu_pedidos` (Topic) - Mensajes JSON canónicos

### Inspeccionar mensajes

#### Ver mensajes en abu_web_pedidos:
```powershell
cd F:\artemis-broker\bin
.\artemis.cmd browser --url tcp://localhost:61616 --user admin --password admin --destination abu_web_pedidos
```

#### Ver mensajes en abu_pedidos (Topic):
Configurar suscripción durable en el consumidor para inspeccionar.

---

## 🧩 Modelo Canónico (JSON)

```json
{
  "metadatos": {
    "fechaPedido": "2026-01-05T14:30:00",
    "origen": "web | marketplace",
    "estado": "pendiente",
    "pedidoId": "uuid"
  },
  "cliente": {
    "nombre": "Anyelo",
    "apellido": "Bustops",
    "tipoIdentificacion": "RUT",
    "identificacion": "16631942-0"
  },
  "direccion": {
    "calle": "Calama",
    "numero": "150",
    "comuna": "Santiago",
    "ciudad": "Santiago",
    "pais": "Chile"
  },
  "contacto": {
    "email": "",
    "telefono": "949728928"
  },
  "productos": [
    {
      "nombre": "Notebook Asus",
      "cantidad": 1,
      "precioUnitario": 365000.0,
      "subtotal": 365000.0
    }
  ],
  "totales": {
    "subtotal": 365000.0,
    "costoEnvio": 5500.0,
    "comision": 0.0,
    "impuesto": 0.0,
    "totalNeto": 370500.0,
    "moneda": "CLP"
  }
}
```

---

## 🔧 Decisiones Técnicas

### 1. Uso de Queues vs Topics

- **abu_web_pedidos** (Queue/ANYCAST): Un solo traductor procesa cada pedido
- **abu_mkp_pedidos** (Queue/ANYCAST): Un solo traductor procesa cada pedido
- **abu_pedidos** (Topic/MULTICAST): Múltiples consumidores (Facturación, Bodega, Analytics) reciben el mismo pedido canónico

### 2. Suscripciones Durables

Los consumidores del topic utilizarán suscripciones durables (`clientID` único) para garantizar que no pierdan mensajes durante reinicios.

### 3. Formato JSON para Modelo Canónico

- Ampliamente soportado
- Fácil deserialización en servicios REST
- Estructura clara y extensible

### 4. Separación Adapter vs Translator

- **Adapter:** Interfaz con sistemas externos (Marketplace REST, SOAP Facturación)
- **Translator:** Transformación de formatos (XML→JSON, JSON→JSON)

### 5. Pipeline Pattern

Uso de `Tubería` + `Procesador` para encadenar transformaciones:
```java
Tuberia tuberia = new Tuberia();
tuberia.agregarProcesador(new WebTranslator());
tuberia.agregarProcesador(new Enricher());
Mensaje resultado = tuberia.ejecutar(mensajeInicial);
```

---

## 📝 Trabajo Pendiente

- [ ] Implementar `FacturacionAdapter` (SOAP client)
- [ ] Configurar suscripción durable para Facturación
- [ ] Implementar DLQ (Dead Letter Queue) para errores
- [ ] Agregar validación de esquema JSON
- [ ] Implementar retry logic con exponential backoff
- [ ] Monitoreo de métricas (throughput, latencia)

---

## 📚 Referencias

- [Apache ActiveMQ Artemis 2.31.2](https://activemq.apache.org/components/artemis/)
- [Jakarta Messaging 3.1 Specification](https://jakarta.ee/specifications/messaging/3.1/)
- [Enterprise Integration Patterns](https://www.enterpriseintegrationpatterns.com/)
- [Spring Boot Events](https://docs.spring.io/spring-framework/reference/core/beans/context-introduction.html#context-functionality-events)

---

## 👨‍💻 Autor

**Anyelo Bustops Galdames**  
Integración de Sistemas Informáticos  
IP Iplacex - Enero 2026
