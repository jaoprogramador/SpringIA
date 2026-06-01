# 🍳 Gastronomía RAG API

¡Bienvenido a **Gastronomía RAG API**! Este proyecto es un motor de búsqueda y asistencia culinaria inteligente basado en la arquitectura **RAG (Retrieval-Augmented Generation)**. Utiliza **Spring AI** para orquestar el flujo, **PostgreSQL (con la extensión pgvector)** como base de datos vectorial para almacenar el conocimiento de libros de recetas en PDF, y **Ollama** en local para la generación de embeddings y respuestas en lenguaje natural.

---

## 🚀 Arquitectura del Sistema

El flujo de información sigue los siguientes pasos:
1. **Ingesta y Limpieza:** Un inicializador lee documentos PDF densos, limpia caracteres corruptos (`0x00`) e invisibles, y fragmenta el texto en bloques óptimos de tokens.
2. **Vectorización (Embeddings):** Cada fragmento se envía a Ollama utilizando el modelo `mxbai-embed-large` para convertirse en un vector de 1024 dimensiones.
3. **Almacenamiento:** Los vectores junto con su contenido de texto se guardan en lotes controlados en la tabla `conceptos_ia`.
4. **Consumo (API REST):** El usuario realiza preguntas; el sistema busca por similitud vectorial las recetas más relevantes en Postgres y se las envía como contexto estructurado a Ollama para que redacte la respuesta final.

---

## 🛠️ Requisitos Previos

Antes de levantar la aplicación, asegúrate de tener instalado y configurado lo siguiente:

* **Java 21** o superior.
* **Maven 3.9+** para la gestión de dependencias y compilación.
* **Docker & Docker Compose** (para levantar la base de datos).
* **Ollama** instalado localmente en tu sistema operativo.

---

## 📦 Configuración del Entorno

### 1. Base de Datos (PostgreSQL + pgvector)
Asegúrate de que tu contenedor Docker de Postgres tenga habilitada la extensión de vectores. Puedes usar una imagen oficial compatible como `pgvector/pgvector:pg17`.

Tu base de datos debe contener las siguientes estructuras (gestionadas automáticamente por Spring AI o creadas manualmente):
* **Base de datos:** `recetas_db`
* **Tabla objetivo:** `conceptos_ia`

### 2. Modelos en Ollama
Abre una terminal en tu sistema y descarga los modelos necesarios ejecutando:

```bash
# Modelo para generar los vectores (Embeddings)
ollama pull mxbai-embed-large

# Modelo para chatear y procesar las respuestas (Llama3, Mistral, etc.)
ollama pull llama3

### 3.ENDPOINT
GET http://localhost:8090/api/v1/recetas/preguntar?query=¿Cómo preparo el tiramisú según el canal?
