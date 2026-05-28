# 🍳 Gastronomía API con Inteligencia Artificial

¡Bienvenido a **Gastronomía API**! Un backend moderno, reactivo y eficiente diseñado para interactuar con modelos de Inteligencia Artificial de última generación de forma gratuita. Este proyecto permite generar contenido gastronómico en texto, realizar streamings de respuestas en tiempo real y crear imágenes realistas de platos culinarios.

---

## 🚀 Tecnologías Utilizadas

* **Java 21**: Aprovechando las últimas mejoras de rendimiento del lenguaje.
* **Spring Boot 3.x**: Base del ecosistema del proyecto.
* **Spring AI**: Framework nativo para la integración simplificada de modelos de IA.
* **Spring WebFlux**: Arquitectura reactiva y no bloqueante para gestionar flujos de datos eficientemente.
* **Lombok**: Para mantener un código limpio libre de boilerplate (Getters, Setters, Constructores).
* **Google Gemini (via GenAI Starter)**: Motor principal para el procesamiento de lenguaje natural y streaming.
* **Hugging Face (Inference API)**: Integración reactiva con el modelo *Stable Diffusion XL* para la generación de imágenes sin coste.

---

## 🛠️ Arquitectura del Sistema (Flujo de Datos)

El proyecto utiliza una arquitectura completamente no bloqueante gracias a Spring WebFlux, permitiendo gestionar peticiones de manera reactiva:
Cliente HTTP (Postman/Web) ]
│
├──► /chat / /full ─────► [ ChatClient (Gemini 2.5-Flash) ]
├──► /stream ───────────► [ Flux Stream (Respuesta parcial continua) ]
└──► /imagen ───────────► [ WebClient Reactivo ──► Hugging Face API ]
---

## 🔌 Endpoints de la API

La URL base para consumir los recursos es: `http://localhost:8080/api/v1/chatGastronomia`

### 1. Chat Simple (Texto plano)
Devuelve la respuesta directa del modelo de IA en una cadena de texto.
* **Método:** `GET`
* **Ruta:** `/`
* **Parámetros:** `message` (String)
* **Ejemplo de uso:** `http://localhost:8080/api/v1/chatGastronomia?message=dame 3 ingredientes clave de la cocina mexicana`

### 2. Chat Completo (Metadata y Tokens)
Devuelve un objeto JSON estructurado que incluye el texto generado y las métricas de consumo de tokens del modelo.
* **Método:** `GET`
* **Ruta:** `/full`
* **Parámetros:** `message` (String)
* **Formato de Respuesta (JSON):**
    ```json
    {
      "text": "La respuesta detallada de la IA...",
      "promptTokens": 15,
      "completionTokens": 45,
      "totalTokens": 60
    }
    ```

### 3. Chat en Streaming (Eventos en Tiempo Real)
Envía la respuesta de la IA de forma progresiva a medida que se genera, optimizando la experiencia de usuario.
* **Método:** `GET`
* **Ruta:** `/stream`
* **Cabecera de Respuesta:** `text/event-stream`
* **Parámetros:** `message` (String)

### 4. Generación de Imágenes (Gratuito)
Genera y devuelve directamente un archivo binario de imagen PNG procesado por *Stable Diffusion*.
* **Método:** `GET`
* **Ruta:** `/imagen`
* **Cabecera de Respuesta:** `image/png`
* **Parámetros:** `message` (String)
* **Ejemplo de uso:** `http://localhost:8080/api/v1/chatGastronomia/imagen?message=un plato de paella valenciana vista desde arriba fotorealista`

---

## ⚙️ Configuración y Variables de Entorno

Por motivos de seguridad, las credenciales de las APIs no se exponen en el archivo `application.yml`. El proyecto requiere que configures las siguientes **Variables de Entorno** en tu sistema operativo antes de arrancar la aplicación:

| Variable | Descripción | Origen |
| :--- | :--- | :--- |
| `GOOGLE_GENAI_API_KEY` | Token de acceso para los modelos de Gemini | Google AI Studio |
| `HUGGINGFACE_API_KEY` | Token de acceso (Read) para Stable Diffusion | Hugging Face Settings |

### Vista del `application.yml`:
```yaml
spring:
  application:
    name: gastronomia-api
  ai:
    google:
      genai:
        api-key: ${GOOGLE_GENAI_API_KEY}
        chat:
          options:
            model: gemini-2.5-flash
            temperature: 0.7

huggingface:
  api-key: ${HUGGINGFACE_API_KEY}
  model-url: [https://api-inference.huggingface.co/models/stabilityai/stable-diffusion-xl-base-1.0](https://api-inference.huggingface.co/models/stabilityai/stable-diffusion-xl-base-1.0)

🛠️ Instalación y Despliegue Local
1.-Clona este repositorio:
	git clone [https://github.com/tu-usuario/SpringIA.git](https://github.com/tu-usuario/SpringIA.git)
2.- Asegúrate de tener tus variables de entorno configuradas en tu sistema (GOOGLE_GENAI_API_KEY y HUGGINGFACE_API_KEY).

3.-Importa el proyecto en tu IDE preferido (Eclipse STS / IntelliJ IDEA) como un proyecto Maven existente.

4.-Refresca las dependencias de Maven (mvn clean install).
5.- 
Ejecuta la clase GastronomiaApiApplication.java como una aplicación Spring Boot.
