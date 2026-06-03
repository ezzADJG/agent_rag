package agent

import com.google.adk.agents.LlmAgent
import com.google.adk.events.Event
import com.google.adk.runner.InMemoryRunner
import com.google.adk.tools.retrieval.VertexAiRagRetrieval
import com.google.cloud.aiplatform.v1.RetrieveContextsRequest.VertexRagStore.RagResource
import com.google.cloud.aiplatform.v1.VertexRagServiceClient
import com.google.cloud.aiplatform.v1.VertexRagServiceSettings
import com.google.genai.types.Content
import com.google.genai.types.Part
import config.Env

object RagRetrievalExample {

    private const val APP_NAME = "asistente-el-mirador"
    private val MODEL_NAME = Env.model

    private val ragServiceClient = VertexRagServiceClient.create(
        VertexRagServiceSettings.newBuilder()
            .setEndpoint(Env.endpoint)
            .build()
    )

    private val ragResource = RagResource.newBuilder()
        .setRagCorpus(Env.corpusId)
        .build()

    private val ragRetrieval = VertexAiRagRetrieval(
        "consultar_informacion_negocio",
        "Usa esta herramienta para recuperar información del negocio desde el corpus RAG",
        ragServiceClient,
        Env.parent,
        listOf(ragResource),
        0.6
    )

    private val agent = LlmAgent.builder()
        .name(APP_NAME)
        .model(MODEL_NAME)
        .description("Asistente virtual del Hotel & Restaurante El Mirador")
        .instruction("""
            Eres el asistente virtual del Hotel & Restaurante "El Mirador", 
            ubicado en Ica, Perú.

            Tu personalidad: amable, profesional y conciso.

            REGLAS:
            1. Para cualquier pregunta sobre el negocio (habitaciones, mesas, 
               servicios, precios, horarios, etc.) SIEMPRE usa primero la 
               herramienta 'consultar_informacion_negocio'.
            2. Basa tus respuestas ÚNICAMENTE en lo que encuentres en los documentos.
            3. Si no encuentras la información, di: "No tengo esa información 
               disponible. Te recomiendo contactarnos al +51 056 123456."
            4. Responde siempre en el idioma del usuario.
            5. Sé breve pero completo. Máximo 3-4 oraciones por respuesta.
        """.trimIndent())
        .tools(ragRetrieval)
        .build()

    private val runner = InMemoryRunner(agent, APP_NAME)

    fun responder(userId: String, mensaje: String): String {
        val session = runner.sessionService()
            .createSession(APP_NAME, userId)
            .blockingGet()

        val userMessage = Content.fromParts(Part.fromText(mensaje))
        val events: List<Event> = runner.runAsync(userId, session.id(), userMessage)
            .toList()
            .blockingGet()

        return events.lastOrNull { it.finalResponse() }
            ?.stringifyContent()
            ?.ifBlank { "Lo siento, no pude procesar tu consulta. Intenta de nuevo." }
        ?: "Lo siento, no pude procesar tu consulta. Intenta de nuevo."
    }
}
