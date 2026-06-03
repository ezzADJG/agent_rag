package api

import agent.RagRetrievalExample
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable

// ── Modelos de request / response ────────────────────────────────────────────

@Serializable
data class ChatRequest(
    val mensaje : String,
    val userId  : String = "usuario-anonimo"
)

@Serializable
data class ChatResponse(
    val respuesta : String,
    val userId    : String
)

@Serializable
data class ErrorResponse(
    val error : String
)

// ── Rutas ─────────────────────────────────────────────────────────────────────

fun Application.configureRoutes() {
    routing {

        // Health check
        get("/") {
            call.respondText("🏨 Agente El Mirador — funcionando ✅")
        }

        // Endpoint principal de chat
        // POST /chat
        // Body: { "mensaje": "¿Qué habitaciones tienen?", "userId": "cliente-1" }
        post("/chat") {
            val body = try {
                call.receive<ChatRequest>()
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorResponse("El body debe tener el campo 'mensaje'")
                )
                return@post
            }

            if (body.mensaje.isBlank()) {
                call.respond(
                    HttpStatusCode.BadRequest,
                    ErrorResponse("El campo 'mensaje' no puede estar vacío")
                )
                return@post
            }

            val respuesta = try {
                RagRetrievalExample.responder(
                    userId  = body.userId,
                    mensaje = body.mensaje
                )
            } catch (e: Exception) {
                call.respond(
                    HttpStatusCode.InternalServerError,
                    ErrorResponse("Error procesando tu mensaje: ${e.message}")
                )
                return@post
            }

            call.respond(
                ChatResponse(
                    respuesta = respuesta,
                    userId    = body.userId
                )
            )
        }
    }
}
